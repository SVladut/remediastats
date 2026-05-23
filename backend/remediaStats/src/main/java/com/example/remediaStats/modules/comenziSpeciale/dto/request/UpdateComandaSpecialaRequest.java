package com.example.remediaStats.modules.comenziSpeciale.dto.request;

import com.example.remediaStats.enums.EnumUrgenta;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/**
 * DTO pentru actualizarea partiala a unei comenzi speciale.
 */
public class UpdateComandaSpecialaRequest {

    @Size(max = 255, message = "Numele pacientului nu trebuie sa depaseasca 255 caractere")
    private String numePacient;

    @Size(max = 50, message = "Numarul de telefon nu trebuie sa depaseasca 50 caractere")
    private String telefon;

    @Size(max = 50, message = "CIM-ul nu trebuie sa depaseasca 50 caractere")
    private String cim;

    @Size(max = 255, message = "Denumirea comerciala nu trebuie sa depaseasca 255 caractere")
    private String denumireComerciala;

    @Size(max = 255, message = "Forma farmaceutica nu trebuie sa depaseasca 255 caractere")
    private String formaFarmaceutica;

    @Size(max = 255, message = "Concentratia nu trebuie sa depaseasca 255 caractere")
    private String concentratie;

    @Size(max = 255, message = "Firma/tara nu trebuie sa depaseasca 255 caractere")
    private String firmaTaraDetinatoareApp;

    private String ambalaj;

    @Min(value = 1, message = "Cantitatea trebuie sa fie cel putin 1")
    private Integer cantitate;

    private EnumUrgenta urgenta;

    private String observatii;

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
}
