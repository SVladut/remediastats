package com.example.remediaStats.modules.nomenclator.mapper;

import com.example.remediaStats.modules.nomenclator.dto.response.MedicamentResponse;
import com.example.remediaStats.modules.nomenclator.model.Medicament;
import org.springframework.stereotype.Component;

/**
 * Mapper pentru conversia între Medicament și DTOs
 */
@Component
public class MedicamentMapper {

    /**
     * Converteste entitate la Response
     */
    public MedicamentResponse toResponse(Medicament entity) {
        if (entity == null) {
            return null;
        }

        return new MedicamentResponse(
            entity.getCim(),
            entity.getDenumireComerciala(),
            entity.getFormaFarmaceutica(),
            entity.getConcentratie(),
            entity.getFirmaTaraDetinatoareApp(),
            entity.getAmbalaj()
        );
    }
}
