package com.example.remediaStats.model;

public class Medicament {

    private String cim;
    private String denumireComerciala;
    private String formaFarmaceutica;
    private String concentratie;
    private String firmaTaraDetinatoareApp;
    private String ambalaj;

    public Medicament() {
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

    private Medicament toMedicament(String cim, Medicament dto) {
        Medicament medicament = new Medicament();
        medicament.setCim(cim);
        medicament.setDenumireComerciala(dto.getDenumireComerciala());
        medicament.setFormaFarmaceutica(dto.getFormaFarmaceutica());
        medicament.setConcentratie(dto.getConcentratie());
        medicament.setFirmaTaraDetinatoareApp(dto.getFirmaTaraDetinatoareApp());
        medicament.setAmbalaj(dto.getAmbalaj());
        return medicament;
    }
}