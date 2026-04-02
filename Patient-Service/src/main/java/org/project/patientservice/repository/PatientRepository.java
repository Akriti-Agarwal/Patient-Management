package org.project.patientservice.repository;

import org.project.patientservice.model.patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface PatientRepository extends JpaRepository<patient, UUID>
{
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email,UUID id);


}

