package com.example.remediaStats.DTO.comenziNormale;

import com.example.remediaStats.enums.EnumStatusComanda;

public class UpdateStatusComandaNormalaRequest {

    private EnumStatusComanda statusComanda;

    public UpdateStatusComandaNormalaRequest() {
    }

    public EnumStatusComanda getStatusComanda() {
        return statusComanda;
    }

    public void setStatusComanda(EnumStatusComanda statusComanda) {
        this.statusComanda = statusComanda;
    }
}