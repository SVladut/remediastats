package com.example.remediaStats.modules.gestiuni.mapper;

import com.example.remediaStats.modules.gestiuni.dto.request.CreateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.request.UpdateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.response.GestiuneResponse;
import com.example.remediaStats.modules.gestiuni.model.Gestiune;
import org.springframework.stereotype.Component;

/**
 * Mapper pentru conversia între Gestiune entity și DTOuri
 */
@Component
public class GestiuneMapper {

    /**
     * Converteste entitate la Response
     */
    public GestiuneResponse toResponse(Gestiune entity) {
        if (entity == null) {
            return null;
        }

        GestiuneResponse response = new GestiuneResponse();
        response.setId(entity.getId());
        response.setNume(entity.getNume());
        response.setDescriere(entity.getDescriere());
        response.setCod(entity.getCod());
        response.setActiva(entity.getActiva());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        response.setCreatedBy(entity.getCreatedBy());
        response.setUpdatedBy(entity.getUpdatedBy());
        
        return response;
    }

    /**
     * Converteste CreateRequest în entity
     */
    public Gestiune toEntity(CreateGestiuneRequest request) {
        if (request == null) {
            return null;
        }

        Gestiune gestiune = new Gestiune();
        gestiune.setNume(request.getNume());
        gestiune.setDescriere(request.getDescriere());
        gestiune.setCod(request.getCod());
        gestiune.setCreatedBy(request.getCreatedBy());
        
        return gestiune;
    }

    /**
     * Updateaza entitate din UpdateRequest
     */
    public void updateEntity(UpdateGestiuneRequest request, Gestiune entity) {
        if (request == null || entity == null) {
            return;
        }

        if (request.getNume() != null) {
            entity.setNume(request.getNume());
        }
        if (request.getDescriere() != null) {
            entity.setDescriere(request.getDescriere());
        }
        if (request.getCod() != null) {
            entity.setCod(request.getCod());
        }
        if (request.getActiva() != null) {
            entity.setActiva(request.getActiva());
        }
        if (request.getUpdatedBy() != null) {
            entity.setUpdatedBy(request.getUpdatedBy());
        }
    }
}
