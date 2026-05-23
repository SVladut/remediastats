package com.example.remediaStats.modules.nomenclator.service;

import com.example.remediaStats.modules.nomenclator.dto.response.MedicamentResponse;
import com.example.remediaStats.modules.nomenclator.mapper.MedicamentMapper;
import com.example.remediaStats.modules.nomenclator.model.Medicament;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.*;

/**
 * Serviciu pentru gestionarea nomenclatorului de medicamente
 */
@Service
public class NomenclatorService {

    private final ObjectMapper objectMapper;
    private final MedicamentMapper mapper;
    private List<Medicament> cache;

    public NomenclatorService(ObjectMapper objectMapper, MedicamentMapper mapper) {
        this.objectMapper = objectMapper;
        this.mapper = mapper;
        this.cache = null;
    }

    /**
     * Obține toate medicamentele din nomenclator
     */
    public List<MedicamentResponse> getAll() {
        return loadCache()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Caută medicamente după cuvânt-cheie
     */
    public List<MedicamentResponse> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }

        String lowerKeyword = keyword.toLowerCase().trim();
        int minChars = 3;
        
        if (lowerKeyword.length() < minChars) {
            return List.of();
        }

        return loadCache()
                .stream()
                .filter(m -> m.getDenumireComerciala() != null && 
                            m.getDenumireComerciala().toLowerCase().contains(lowerKeyword))
                .limit(30)
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Caută medicament după CIM
     */
    public Optional<MedicamentResponse> searchByCim(String cim) {
        if (cim == null || cim.isBlank()) {
            return Optional.empty();
        }

        return loadCache()
                .stream()
                .filter(m -> cim.equalsIgnoreCase(m.getCim()))
                .findFirst()
                .map(mapper::toResponse);
    }

    /**
     * Reîncarcă cache-ul
     */
    public void refreshCache() {
        this.cache = null;
        loadCache();
    }

    /**
     * Încarcă cache-ul din fișierul JSON
     */
    private List<Medicament> loadCache() {
        if (cache != null) {
            return cache;
        }

        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("nomenclator_by_cim.json")) {

            if (inputStream == null) {
                throw new RuntimeException("Nu am găsit fișierul nomenclator_by_cim.json în resources.");
            }

            Map<String, Medicament> map = objectMapper.readValue(
                    inputStream,
                    new TypeReference<LinkedHashMap<String, Medicament>>() {}
            );

            cache = map.entrySet()
                    .stream()
                    .map(entry -> {
                        Medicament medicament = entry.getValue();
                        if (medicament != null && (medicament.getCim() == null || medicament.getCim().isBlank())) {
                            medicament.setCim(entry.getKey());
                        }
                        return medicament;
                    })
                    .filter(Objects::nonNull)
                    .toList();
            return cache;

        } catch (Exception e) {
            throw new RuntimeException("Eroare la citirea nomenclatorului.", e);
        }
    }
}
