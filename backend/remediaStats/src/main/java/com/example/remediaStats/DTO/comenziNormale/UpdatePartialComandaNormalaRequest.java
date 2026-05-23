package com.example.remediaStats.DTO.comenziNormale;

import com.example.remediaStats.enums.EnumUrgenta;

import java.time.LocalDateTime;

public class UpdatePartialComandaNormalaRequest {

    private String cim;
    private String denumireComerciala;
    private String formaFarmaceutica;
    private String concentratie;
    private String firmaTaraDetinatoareApp;
    private String ambalaj;
    private Integer cantitate;
    private Integer cantitateAi;
    private EnumUrgenta urgenta;
    private LocalDateTime dataPropunere;
    private LocalDateTime dataComanda;
    private LocalDateTime dataReceptionare;

    public UpdatePartialComandaNormalaRequest() {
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