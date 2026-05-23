package com.example.remediaStats.modules.comenziNormale.mapper;

import com.example.remediaStats.model.ComandaNormala;
import com.example.remediaStats.modules.comenziNormale.dto.request.CreateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.request.UpdateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.response.ComandaNormalaResponse;
import org.springframework.stereotype.Component;

/**
 * Mapper pentru conversii între ComandaNormala entity și DTOuri
 */
@Component
public class ComandaNormalaMapper {
    
    /**
     * Converteste o entitate ComandaNormala în response DTO
     */
    public ComandaNormalaResponse toResponse(ComandaNormala entity) {
        if (entity == null) {
            return null;
        }
        
        ComandaNormalaResponse response = new ComandaNormalaResponse();
        response.setId(entity.getId());
        response.setIdUser(entity.getIdUser());
        response.setCim(entity.getCim());
        response.setDenumireComerciala(entity.getDenumireComerciala());
        response.setFormaFarmaceutica(entity.getFormaFarmaceutica());
        response.setConcentratie(entity.getConcentratie());
        response.setFirmaTaraDetinatoareApp(entity.getFirmaTaraDetinatoareApp());
        response.setAmbalaj(entity.getAmbalaj());
        response.setCantitate(entity.getCantitate());
        response.setCantitateAi(entity.getCantitateAi());
        response.setUrgenta(entity.getUrgenta());
        response.setStatusComanda(entity.getStatusComanda());
        response.setDataPropunere(entity.getDataPropunere());
        response.setDataComanda(entity.getDataComanda());
        response.setDataReceptionare(entity.getDataReceptionare());
        
        return response;
    }
    
    /**
     * Converteste CreateComandaNormalaRequest în entitate ComandaNormala
     */
    public ComandaNormala toEntity(CreateComandaNormalaRequest request) {
        if (request == null) {
            return null;
        }
        
        ComandaNormala entity = new ComandaNormala();
        entity.setIdUser(request.getIdUser());
        entity.setCim(request.getCim());
        entity.setDenumireComerciala(request.getDenumireComerciala());
        entity.setFormaFarmaceutica(request.getFormaFarmaceutica());
        entity.setConcentratie(request.getConcentratie());
        entity.setFirmaTaraDetinatoareApp(request.getFirmaTaraDetinatoareApp());
        entity.setAmbalaj(request.getAmbalaj());
        entity.setCantitate(request.getCantitate());
        entity.setCantitateAi(request.getCantitateAi());
        entity.setUrgenta(request.getUrgenta());
        
        // Status se setează în service cu logica corespunzătoare
        if (request.getStatusComanda() != null) {
            entity.setStatusComanda(request.getStatusComanda());
        }
        
        return entity;
    }
    
    /**
     * Actualizează o entitate existentă cu date din UpdateComandaNormalaRequest
     */
    public void updateEntity(UpdateComandaNormalaRequest request, ComandaNormala entity) {
        if (request == null || entity == null) {
            return;
        }
        
        if (request.getDenumireComerciala() != null) {
            entity.setDenumireComerciala(request.getDenumireComerciala());
        }
        if (request.getFormaFarmaceutica() != null) {
            entity.setFormaFarmaceutica(request.getFormaFarmaceutica());
        }
        if (request.getConcentratie() != null) {
            entity.setConcentratie(request.getConcentratie());
        }
        if (request.getFirmaTaraDetinatoareApp() != null) {
            entity.setFirmaTaraDetinatoareApp(request.getFirmaTaraDetinatoareApp());
        }
        if (request.getAmbalaj() != null) {
            entity.setAmbalaj(request.getAmbalaj());
        }
        if (request.getCantitate() != null) {
            entity.setCantitate(request.getCantitate());
        }
        if (request.getCantitateAi() != null) {
            entity.setCantitateAi(request.getCantitateAi());
        }
        if (request.getUrgenta() != null) {
            entity.setUrgenta(request.getUrgenta());
        }
    }
}
