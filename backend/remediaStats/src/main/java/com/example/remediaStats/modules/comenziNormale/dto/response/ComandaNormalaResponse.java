package com.example.remediaStats.modules.comenziNormale.dto.response;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * DTO pentru răspunsul unei comenzi normale
 */
public class ComandaNormalaResponse {
    
    private Long id;
    private Long idUser;
    private String cim;
    private String denumireComerciala;
    private String formaFarmaceutica;
    private String concentratie;
    private String firmaTaraDetinatoareApp;
    private String ambalaj;
    private Integer cantitate;
    private Integer cantitateAi;
    private EnumUrgenta urgenta;
    private EnumStatusComanda statusComanda;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataPropunere;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataComanda;
    
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime dataReceptionare;

    // Constructors
    public ComandaNormalaResponse() {
    }

    public ComandaNormalaResponse(Long id, Long idUser, String cim, String denumireComerciala,
                                 String formaFarmaceutica, String concentratie,
                                 String firmaTaraDetinatoareApp, String ambalaj,
                                 Integer cantitate, Integer cantitateAi,
                                 EnumUrgenta urgenta, EnumStatusComanda statusComanda,
                                 LocalDateTime dataPropunere, LocalDateTime dataComanda,
                                 LocalDateTime dataReceptionare) {
        this.id = id;
        this.idUser = idUser;
        this.cim = cim;
        this.denumireComerciala = denumireComerciala;
        this.formaFarmaceutica = formaFarmaceutica;
        this.concentratie = concentratie;
        this.firmaTaraDetinatoareApp = firmaTaraDetinatoareApp;
        this.ambalaj = ambalaj;
        this.cantitate = cantitate;
        this.cantitateAi = cantitateAi;
        this.urgenta = urgenta;
        this.statusComanda = statusComanda;
        this.dataPropunere = dataPropunere;
        this.dataComanda = dataComanda;
        this.dataReceptionare = dataReceptionare;
    }

    // Getters and Setters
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

    public Integer getCantitateAi() {
        return cantitateAi;
    }

    public void setCantitateAi(Integer cantitateAi) {
        this.cantitateAi = cantitateAi;
    }

    public EnumUrgenta getUrgenta() {
        return urgenta;
    }

    public void setUrgenta(EnumUrgenta urgenta) {
        this.urgenta = urgenta;
    }

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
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
}
