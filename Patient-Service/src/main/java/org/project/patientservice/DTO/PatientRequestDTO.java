package org.project.patientservice.DTO;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.project.patientservice.Validators.CreatePatientValidationGroup;

public class PatientRequestDTO
{
    @NotBlank(message ="name is required")
    @Size(max=100, message="name cannot exceed 100 characters")
    private String name;

    @NotBlank()
    @Email(message="email should be valid")
    private String email;

    @NotBlank
    private String address;

    @NotNull
    private String date_Of_Birth;

    @NotBlank(groups= CreatePatientValidationGroup.class , message=" registered date is not required")
    private String registered_date;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDate_Of_Birth() {
        return date_Of_Birth;
    }

    public void setDate_Of_Birth(String date_Of_Birth) {
        this.date_Of_Birth = date_Of_Birth;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegistered_date() {
        return registered_date;
    }

    public void setRegistered_date(String registered_date) {
        this.registered_date = registered_date;
    }
}
