package com.example.remediaStats.model;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "comanda_normala")
public class ComandaNormala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Column(name = "cim", nullable = false, length = 50)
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

    @Column(name = "cantitate_ai")
    private Integer cantitateAi;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgenta", nullable = false, length = 20)
    private EnumUrgenta urgenta;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_comanda", nullable = false, length = 30)
    private EnumStatusComanda statusComanda;

    @Column(name = "data_propunere", nullable = false)
    private LocalDateTime dataPropunere;

    @Column(name = "data_comanda")
    private LocalDateTime dataComanda;

    @Column(name = "data_receptionare")
    private LocalDateTime dataReceptionare;

    public ComandaNormala() {
    }

    public Long getId() {
        return id;
    }

    public Long getIdUser() {
        return idUser;
    }

    public String getCim() {
        return cim;
    }

    public String getDenumireComerciala() {
        return denumireComerciala;
    }

    public String getFormaFarmaceutica() {
        return formaFarmaceutica;
    }

    public String getConcentratie() {
        return concentratie;
    }

    public String getFirmaTaraDetinatoareApp() {
        return firmaTaraDetinatoareApp;
    }

    public String getAmbalaj() {
        return ambalaj;
    }

    public Integer getCantitate() {
        return cantitate;
    }

    public Integer getCantitateAi() {
        return cantitateAi;
    }

    public EnumUrgenta getUrgenta() {
        return urgenta;
    }

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public LocalDateTime getDataPropunere() {
        return dataPropunere;
    }

    public LocalDateTime getDataComanda() {
        return dataComanda;
    }

    public LocalDateTime getDataReceptionare() {
        return dataReceptionare;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setIdUser(Long idUser) {
        this.idUser = idUser;
    }

    public void setCim(String cim) {
        this.cim = cim;
    }

    public void setDenumireComerciala(String denumireComerciala) {
        this.denumireComerciala = denumireComerciala;
    }

    public void setFormaFarmaceutica(String formaFarmaceutica) {
        this.formaFarmaceutica = formaFarmaceutica;
    }

    public void setConcentratie(String concentratie) {
        this.concentratie = concentratie;
    }

    public void setFirmaTaraDetinatoareApp(String firmaTaraDetinatoareApp) {
        this.firmaTaraDetinatoareApp = firmaTaraDetinatoareApp;
    }

    public void setAmbalaj(String ambalaj) {
        this.ambalaj = ambalaj;
    }

    public void setCantitate(Integer cantitate) {
        this.cantitate = cantitate;
    }

    public void setCantitateAi(Integer cantitateAi) {
        this.cantitateAi = cantitateAi;
    }

    public void setUrgenta(EnumUrgenta urgenta) {
        this.urgenta = urgenta;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }

    public void setDataPropunere(LocalDateTime dataPropunere) {
        this.dataPropunere = dataPropunere;
    }

    public void setDataComanda(LocalDateTime dataComanda) {
        this.dataComanda = dataComanda;
    }

    public void setDataReceptionare(LocalDateTime dataReceptionare) {
        this.dataReceptionare = dataReceptionare;
    }
}