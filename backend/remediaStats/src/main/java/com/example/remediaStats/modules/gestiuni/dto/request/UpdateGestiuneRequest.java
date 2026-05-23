package com.example.remediaStats.modules.gestiuni.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO pentru actualizarea unei gestiuni
 */
public class UpdateGestiuneRequest {
    
    @NotNull(message = "ID-ul gestiunii este obligatoriu")
    private Long id;
    
    @NotBlank(message = "Numele gestiunii este obligatoriu")
    @Size(min = 2, max = 100, message = "Numele trebuie să aibă între 2 și 100 caractere")
    private String nume;
    
    private String descriere;
    
    @NotBlank(message = "Codul gestiunii este obligatoriu")
    @Size(min = 2, max = 20, message = "Codul trebuie să aibă între 2 și 20 caractere")
    private String cod;
    
    private Boolean activa;
    
    private Long updatedBy;

    // Constructors
    public UpdateGestiuneRequest() {
    }

    public UpdateGestiuneRequest(Long id, String nume, String cod) {
        this.id = id;
        this.nume = nume;
        this.cod = cod;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Boolean getActiva() {
        return activa;
    }

    public void setActiva(Boolean activa) {
        this.activa = activa;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
