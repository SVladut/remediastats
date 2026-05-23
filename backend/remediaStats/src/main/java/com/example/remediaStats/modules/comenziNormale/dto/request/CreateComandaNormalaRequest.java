package com.example.remediaStats.modules.comenziNormale.dto.request;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import jakarta.validation.constraints.*;

/**
 * DTO pentru crearea unei comenzi normale noi
 */
public class CreateComandaNormalaRequest {
    
    @NotNull(message = "ID-ul utilizatorului este obligatoriu")
    private Long idUser;
    
    @NotBlank(message = "CIM-ul este obligatoriu")
    @Size(min = 1, max = 50, message = "CIM-ul trebuie să aibă între 1 și 50 caractere")
    private String cim;
    
    @NotBlank(message = "Denumirea comercială este obligatorie")
    @Size(max = 255, message = "Denumirea nu trebuie să depășească 255 caractere")
    private String denumireComerciala;
    
    @Size(max = 255, message = "Forma farmaceutică nu trebuie să depășească 255 caractere")
    private String formaFarmaceutica;
    
    @Size(max = 255, message = "Concentrația nu trebuie să depășească 255 caractere")
    private String concentratie;
    
    @Size(max = 255, message = "Firma/țara nu trebuie să depășească 255 caractere")
    private String firmaTaraDetinatoareApp;
    
    private String ambalaj;
    
    @NotNull(message = "Cantitatea este obligatorie")
    @Min(value = 1, message = "Cantitatea trebuie să fie cel puțin 1")
    private Integer cantitate;
    
    @Min(value = 0, message = "Cantitatea AI trebuie să fie cel puțin 0")
    private Integer cantitateAi;
    
    @NotNull(message = "Urgența este obligatorie")
    private EnumUrgenta urgenta;
    
    private EnumStatusComanda statusComanda;

    // Constructors
    public CreateComandaNormalaRequest() {
    }

    public CreateComandaNormalaRequest(Long idUser, String cim, String denumireComerciala,
                                      String formaFarmaceutica, String concentratie,
                                      String firmaTaraDetinatoareApp, String ambalaj,
                                      Integer cantitate, Integer cantitateAi,
                                      EnumUrgenta urgenta) {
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
    }

    // Getters and Setters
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
}
