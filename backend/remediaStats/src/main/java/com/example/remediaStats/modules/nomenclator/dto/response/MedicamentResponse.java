package com.example.remediaStats.modules.nomenclator.dto.response;

/**
 * DTO pentru răspunsul unui medicament din nomenclator
 */
public class MedicamentResponse {
    
    private String cim;
    private String denumireComerciala;
    private String formaFarmaceutica;
    private String concentratie;
    private String firmaTaraDetinatoareApp;
    private String ambalaj;

    // Constructors
    public MedicamentResponse() {
    }

    public MedicamentResponse(String cim, String denumireComerciala, String formaFarmaceutica,
                              String concentratie, String firmaTaraDetinatoareApp, String ambalaj) {
        this.cim = cim;
        this.denumireComerciala = denumireComerciala;
        this.formaFarmaceutica = formaFarmaceutica;
        this.concentratie = concentratie;
        this.firmaTaraDetinatoareApp = firmaTaraDetinatoareApp;
        this.ambalaj = ambalaj;
    }

    // Getters and Setters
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
}
