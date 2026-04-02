package org.project.patientservice.PatientService;

import billing.BillingServiceGrpc;
import org.project.patientservice.DTO.PatientRequestDTO;
import org.project.patientservice.DTO.PatientResponseDTO;
import org.project.patientservice.Exception.EmailAlreadyExistsException;
import org.project.patientservice.Exception.PatientNotFoundException;
import org.project.patientservice.Mapper.PatientMapper;
import org.project.patientservice.grpc.BillingServiceGrpcClient;
import org.project.patientservice.kafka.KafkaProducer;
import org.project.patientservice.model.patient;
import org.project.patientservice.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class PatientService
{
    private final KafkaProducer kafkaProducer;
    private PatientRepository patientRepository;
    private final BillingServiceGrpcClient billingServiceGrpcClient;

    public PatientService (PatientRepository patientRepository, BillingServiceGrpcClient billingServiceGrpcClient, KafkaProducer kafkaProducer) {
        this.patientRepository = patientRepository;
        this.billingServiceGrpcClient = billingServiceGrpcClient;
        this.kafkaProducer = kafkaProducer;
    }
    public List<PatientResponseDTO> getPatients()
    {
        List<patient> patients = patientRepository.findAll();

        return patients.stream()
                .map(PatientMapper :: toDTO).toList();
    }

    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO) {
        if(patientRepository.existsByEmail(patientRequestDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email already exists: " + patientRequestDTO.getEmail());
        }

        // 1. Save to DB
        patient newPatient = patientRepository.save(PatientMapper.toModel(patientRequestDTO));
        System.out.println("Method reached!");
       //  2. Wrap gRPC in a try-catch to prevent it from killing the Kafka step
        try {
            billingServiceGrpcClient.createBillingAccount(
                    newPatient.getId().toString(),
                    newPatient.getName(),
                    newPatient.getEmail()
            );
        } catch (Exception e) {
            // Log the error so you know billing failed, but don't stop the code
            System.err.println("GRPC Billing Call Failed: " + e.getMessage());
        }

       //  3. This will now run even if gRPC timed out
        try {
            kafkaProducer.sendEvent(newPatient);
            System.out.println("Kafka event sent!");
        } catch (Exception e) {
            System.err.println("Kafka failed: " + e.getMessage());
        }

        return PatientMapper.toDTO(newPatient);
    }
    public PatientResponseDTO updatePatient(UUID id, PatientRequestDTO patientRequestDTO) {
        patient patient = patientRepository.findById(id).orElseThrow(
                ()-> new PatientNotFoundException("patient not found with id" +id));
        if(patientRepository.existsByEmailAndIdNot(patientRequestDTO.getEmail(),id)) {
            throw new EmailAlreadyExistsException("A patient with such email already exists"+ patientRequestDTO.getEmail());
        }
        patient.setName(patientRequestDTO.getName());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setDate_of_birth(LocalDate.parse(patientRequestDTO.getDate_Of_Birth()));
        patient updatedPatient = patientRepository.save(patient);
        return PatientMapper.toDTO(updatedPatient);
    }
    public void deletePatient(UUID id) {
        patientRepository.deleteById(id);
    }
}
