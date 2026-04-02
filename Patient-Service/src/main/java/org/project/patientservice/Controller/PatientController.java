package org.project.patientservice.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import org.project.patientservice.DTO.PatientRequestDTO;
import org.project.patientservice.DTO.PatientResponseDTO;
import org.project.patientservice.PatientService.PatientService;
import org.project.patientservice.Validators.CreatePatientValidationGroup;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/patients")
@Tag(name="patient", description= " API for managing patients")
public class PatientController
{
    private final PatientService patientService;
    public PatientController(PatientService patientService)
    {
        this.patientService = patientService;
    }
    @GetMapping
    @Operation(summary = " Get Patients")
    public ResponseEntity<List<PatientResponseDTO>> getPatients()
    {
       List<PatientResponseDTO> patientResponseDTOList = patientService.getPatients();
       return ResponseEntity.ok(patientResponseDTOList);
    }
    @PostMapping
    @Operation(summary = "create a patient")
    public ResponseEntity<PatientResponseDTO> createPatient(@Validated({Default.class, CreatePatientValidationGroup.class}) @RequestBody PatientRequestDTO patientRequestDTO)
    {
        PatientResponseDTO patientResponseDTO = patientService.createPatient(patientRequestDTO);
        return  ResponseEntity.status(HttpStatus.CREATED).body(patientResponseDTO);
    }
    @PutMapping("/{id}")
    @Operation(summary="update a patient")
    public ResponseEntity<PatientResponseDTO> updatedPatient(@Validated({Default.class}) @RequestBody PatientRequestDTO patientRequestDTO, @PathVariable UUID id)
    {
     PatientResponseDTO patientResponseDTO =patientService.updatePatient(id,patientRequestDTO);
     return ResponseEntity.ok(patientResponseDTO);
    }
    @DeleteMapping("/{id}")
    @Operation(summary="delete a patient")
    public ResponseEntity<Void> deletePatient(@PathVariable UUID id)
    {
        patientService.deletePatient(id);
        return ResponseEntity.noContent().build();
    }


}
