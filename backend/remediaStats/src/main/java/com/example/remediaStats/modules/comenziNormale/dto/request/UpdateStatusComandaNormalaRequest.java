package com.example.remediaStats.modules.comenziNormale.dto.request;

import com.example.remediaStats.enums.EnumStatusComanda;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pentru schimbarea statusului unei comenzi normale
 */
public class UpdateStatusComandaNormalaRequest {
    
    @NotNull(message = "Noul status este obligatoriu")
    private EnumStatusComanda statusComanda;

    public UpdateStatusComandaNormalaRequest() {
    }

    public UpdateStatusComandaNormalaRequest(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }
}
