package com.example.remediaStats.modules.comenziSpeciale.mapper;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.CreateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.UpdateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.response.ComandaSpecialaResponse;
import com.example.remediaStats.modules.comenziSpeciale.model.ComandaSpeciala;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Mapper pentru comenzile speciale.
 */
@Component
public class ComandaSpecialaMapper {

    public ComandaSpeciala toEntity(CreateComandaSpecialaRequest request) {
        if (request == null) {
            return null;
        }

        ComandaSpeciala entity = new ComandaSpeciala();
        entity.setIdUser(request.getIdUser());
        entity.setNumePacient(request.getNumePacient());
        entity.setTelefon(request.getTelefon());
        entity.setCim(trimToNull(request.getCim()));
        entity.setDenumireComerciala(request.getDenumireComerciala());
        entity.setFormaFarmaceutica(trimToNull(request.getFormaFarmaceutica()));
        entity.setConcentratie(trimToNull(request.getConcentratie()));
        entity.setFirmaTaraDetinatoareApp(trimToNull(request.getFirmaTaraDetinatoareApp()));
        entity.setAmbalaj(trimToNull(request.getAmbalaj()));
        entity.setCantitate(request.getCantitate());
        entity.setUrgenta(request.getUrgenta());
        entity.setStatusComanda(request.getStatusComanda() != null ? request.getStatusComanda() : EnumStatusComanda.NECOMANDAT);
        entity.setObservatii(trimToNull(request.getObservatii()));
        entity.setDataPropunere(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        return entity;
    }

    public ComandaSpecialaResponse toResponse(ComandaSpeciala entity) {
        if (entity == null) {
            return null;
        }

        ComandaSpecialaResponse response = new ComandaSpecialaResponse();
        response.setId(entity.getId());
        response.setIdUser(entity.getIdUser());
        response.setNumePacient(entity.getNumePacient());
        response.setTelefon(entity.getTelefon());
        response.setCim(entity.getCim());
        response.setDenumireComerciala(entity.getDenumireComerciala());
        response.setFormaFarmaceutica(entity.getFormaFarmaceutica());
        response.setConcentratie(entity.getConcentratie());
        response.setFirmaTaraDetinatoareApp(entity.getFirmaTaraDetinatoareApp());
        response.setAmbalaj(entity.getAmbalaj());
        response.setCantitate(entity.getCantitate());
        response.setStatusComanda(entity.getStatusComanda());
        response.setUrgenta(entity.getUrgenta());
        response.setObservatii(entity.getObservatii());
        response.setDataPropunere(entity.getDataPropunere());
        response.setDataComanda(entity.getDataComanda());
        response.setDataReceptionare(entity.getDataReceptionare());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        return response;
    }

    public void updateEntity(UpdateComandaSpecialaRequest request, ComandaSpeciala entity) {
        if (request == null || entity == null) {
            return;
        }

        if (request.getNumePacient() != null) {
            entity.setNumePacient(request.getNumePacient());
        }
        if (request.getTelefon() != null) {
            entity.setTelefon(request.getTelefon());
        }
        if (request.getCim() != null) {
            entity.setCim(trimToNull(request.getCim()));
        }
        if (request.getDenumireComerciala() != null) {
            entity.setDenumireComerciala(request.getDenumireComerciala());
        }
        if (request.getFormaFarmaceutica() != null) {
            entity.setFormaFarmaceutica(trimToNull(request.getFormaFarmaceutica()));
        }
        if (request.getConcentratie() != null) {
            entity.setConcentratie(trimToNull(request.getConcentratie()));
        }
        if (request.getFirmaTaraDetinatoareApp() != null) {
            entity.setFirmaTaraDetinatoareApp(trimToNull(request.getFirmaTaraDetinatoareApp()));
        }
        if (request.getAmbalaj() != null) {
            entity.setAmbalaj(trimToNull(request.getAmbalaj()));
        }
        if (request.getCantitate() != null) {
            entity.setCantitate(request.getCantitate());
        }
        if (request.getUrgenta() != null) {
            entity.setUrgenta(request.getUrgenta());
        }
        if (request.getObservatii() != null) {
            entity.setObservatii(trimToNull(request.getObservatii()));
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
