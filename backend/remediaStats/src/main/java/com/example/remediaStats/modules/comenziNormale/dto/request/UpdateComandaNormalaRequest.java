package com.example.remediaStats.modules.comenziNormale.dto.request;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import jakarta.validation.constraints.*;

/**
 * DTO pentru actualizarea parțială a unei comenzi normale
 */
public class UpdateComandaNormalaRequest {
    
    @Size(max = 255, message = "Denumirea nu trebuie să depășească 255 caractere")
    private String denumireComerciala;
    
    @Size(max = 255, message = "Forma farmaceutică nu trebuie să depășească 255 caractere")
    private String formaFarmaceutica;
    
    @Size(max = 255, message = "Concentrația nu trebuie să depășească 255 caractere")
    private String concentratie;
    
    @Size(max = 255, message = "Firma/țara nu trebuie să depășească 255 caractere")
    private String firmaTaraDetinatoareApp;
    
    private String ambalaj;
    
    @Min(value = 1, message = "Cantitatea trebuie să fie cel puțin 1")
    private Integer cantitate;
    
    @Min(value = 0, message = "Cantitatea AI trebuie să fie cel puțin 0")
    private Integer cantitateAi;
    
    private EnumUrgenta urgenta;

    // Constructors
    public UpdateComandaNormalaRequest() {
    }

    // Getters and Setters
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
}
