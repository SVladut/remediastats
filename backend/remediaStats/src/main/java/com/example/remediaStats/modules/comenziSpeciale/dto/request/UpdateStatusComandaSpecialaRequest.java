package com.example.remediaStats.modules.comenziSpeciale.dto.request;

import com.example.remediaStats.enums.EnumStatusComanda;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pentru actualizarea statusului unei comenzi speciale.
 */
public class UpdateStatusComandaSpecialaRequest {

    @NotNull(message = "Noul status este obligatoriu")
    private EnumStatusComanda statusComanda;

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }
}
