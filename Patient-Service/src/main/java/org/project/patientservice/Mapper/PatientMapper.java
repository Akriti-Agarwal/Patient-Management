package org.project.patientservice.Mapper;

import org.project.patientservice.DTO.PatientRequestDTO;
import org.project.patientservice.DTO.PatientResponseDTO;
import org.project.patientservice.model.patient;

import java.time.LocalDate;

public class PatientMapper
{
    public static PatientResponseDTO toDTO(patient patient)
    {
        PatientResponseDTO patientResponseDTO = new PatientResponseDTO();
        patientResponseDTO.setAddress(patient.getAddress());
        patientResponseDTO.setName(patient.getName());
        patientResponseDTO.setId(patient.getId().toString());
        patientResponseDTO.setEmail(patient.getEmail());
        patientResponseDTO.setDateOfBirth(patient.getDate_of_birth().toString());

        return patientResponseDTO;
    }
    public static patient toModel(PatientRequestDTO patientRequestDTO)
    {
        patient patient = new patient();
        patient.setName(patientRequestDTO.getName());
        patient.setEmail(patientRequestDTO.getEmail());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setDate_of_birth(LocalDate.parse(patientRequestDTO.getDate_Of_Birth()));
        patient.setregistered_date(LocalDate.parse(patientRequestDTO.getRegistered_date()));
        return patient;
    }
}
