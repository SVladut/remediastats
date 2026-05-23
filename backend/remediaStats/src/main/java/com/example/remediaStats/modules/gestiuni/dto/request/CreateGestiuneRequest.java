package com.example.remediaStats.modules.gestiuni.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO pentru crearea unei gestiuni
 */
public class CreateGestiuneRequest {
    
    @NotBlank(message = "Numele gestiunii este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    private String nume;
    
    private String descriere;
    
    @NotBlank(message = "Codul gestiunii este obligatoriu")
    @Size(min = 2, max = 20, message = "Codul trebuie să aibă între 2 și 20 caractere")
    private String cod;
    
    private Long createdBy;

    // Constructors
    public CreateGestiuneRequest() {
    }

    public CreateGestiuneRequest(String nume, String cod) {
        this.nume = nume;
        this.cod = cod;
    }

    // Getters and Setters
    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public String getCod() {
        return cod;
    }

    public void setCod(String cod) {
        this.cod = cod;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
}
