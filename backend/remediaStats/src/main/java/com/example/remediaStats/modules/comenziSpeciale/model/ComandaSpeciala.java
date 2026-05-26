package com.example.remediaStats.modules.comenziSpeciale.model;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Entitate pentru comenzile speciale.
 */
@Entity
@Table(name = "comanda_speciala")
public class ComandaSpeciala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "nume_pacient", nullable = false, length = 255)
    private String numePacient;

    @Column(name = "telefon", nullable = false, length = 50)
    private String telefon;

    @Column(name = "cim", length = 50)
    private String cim;

    @Column(name = "denumire_comerciala", nullable = false, length = 255)
    private String denumireComerciala;

    @Column(name = "forma_farmaceutica", length = 255)
    private String formaFarmaceutica;

    @Column(name = "concentratie", length = 255)
    private String concentratie;

    @Column(name = "firma_tara_detinatoare_app", length = 255)
    private String firmaTaraDetinatoareApp;

    @Column(name = "ambalaj", columnDefinition = "TEXT")
    private String ambalaj;

    @Column(name = "cantitate", nullable = false)
    private Integer cantitate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_comanda", nullable = false, length = 30)
    private EnumStatusComanda statusComanda;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgenta", nullable = false, length = 20)
    private EnumUrgenta urgenta;

    @Column(name = "observatii", columnDefinition = "TEXT")
    private String observatii;

    @Column(name = "data_propunere", nullable = false)
    private LocalDateTime dataPropunere;

    @Column(name = "data_comanda")
    private LocalDateTime dataComanda;

    @Column(name = "data_receptionare")
    private LocalDateTime dataReceptionare;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = (LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        if (statusComanda == null) {
            statusComanda = EnumStatusComanda.NECOMANDAT;
        }
        if (urgenta == null) {
            urgenta = EnumUrgenta.SCAZUT;
        }
        if (dataPropunere == null) {
            dataPropunere = now;
        }
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIdUser() {
        return idUser;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    public String getNumePacient() {
        return numePacient;
    }

    public void setNumePacient(String numePacient) {
        this.numePacient = numePacient;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getCim() {
        return cim;
    }

    public void setCim(String cim) {
        this.cim = cim;
    }

    public String getDenumireComerciala() {
        return denumireComerciala;
    }

    public void setDenumireComerciala(String denumireComerciala) {
        this.denumireComerciala = denumireComerciala;
    }

    public String getFormaFarmaceutica() {
        return formaFarmaceutica;
    }

    public void setFormaFarmaceutica(String formaFarmaceutica) {
        this.formaFarmaceutica = formaFarmaceutica;
    }

    public String getConcentratie() {
        return concentratie;
    }

    public void setConcentratie(String concentratie) {
        this.concentratie = concentratie;
    }

    public String getFirmaTaraDetinatoareApp() {
        return firmaTaraDetinatoareApp;
    }

    public void setFirmaTaraDetinatoareApp(String firmaTaraDetinatoareApp) {
        this.firmaTaraDetinatoareApp = firmaTaraDetinatoareApp;
    }

    public String getAmbalaj() {
        return ambalaj;
    }

    public void setAmbalaj(String ambalaj) {
        this.ambalaj = ambalaj;
    }

    public Integer getCantitate() {
        return cantitate;
    }

    public void setCantitate(Integer cantitate) {
        this.cantitate = cantitate;
    }

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }

    public EnumUrgenta getUrgenta() {
        return urgenta;
    }

    public void setUrgenta(EnumUrgenta urgenta) {
        this.urgenta = urgenta;
    }

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }

    public LocalDateTime getDataPropunere() {
        return dataPropunere;
    }

    public void setDataPropunere(LocalDateTime dataPropunere) {
        this.dataPropunere = dataPropunere;
    }

    public LocalDateTime getDataComanda() {
        return dataComanda;
    }

    public void setDataComanda(LocalDateTime dataComanda) {
        this.dataComanda = dataComanda;
    }

    public LocalDateTime getDataReceptionare() {
        return dataReceptionare;
    }

    public void setDataReceptionare(LocalDateTime dataReceptionare) {
        this.dataReceptionare = dataReceptionare;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
