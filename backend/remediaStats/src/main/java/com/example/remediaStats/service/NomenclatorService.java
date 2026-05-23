package com.example.remediaStats.service;

import com.example.remediaStats.model.Medicament;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NomenclatorService {

    private final ObjectMapper objectMapper;

    public NomenclatorService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<Medicament> getAll() {
        try (InputStream inputStream = getClass().getClassLoader()
                .getResourceAsStream("nomenclator_by_cim.json")) {

            if (inputStream == null) {
                throw new RuntimeException("Nu am găsit fișierul nomenclator_by_cim.json în resources.");
            }

            Map<String, Medicament> map = objectMapper.readValue(
                    inputStream,
                    new TypeReference<LinkedHashMap<String, Medicament>>() {}
            );

            return map.entrySet()
                    .stream()
                    .map(entry -> toMedicament(entry.getKey(), entry.getValue()))
                    .toList();

        } catch (Exception e) {
            throw new RuntimeException("Eroare la citirea nomenclatorului.", e);
        }
    }

    private Medicament toMedicament(String cim, Medicament source) {
        Medicament medicament = new Medicament();
        medicament.setCim(cim);
        medicament.setDenumireComerciala(source.getDenumireComerciala());
        medicament.setFormaFarmaceutica(source.getFormaFarmaceutica());
        medicament.setConcentratie(source.getConcentratie());
        medicament.setFirmaTaraDetinatoareApp(source.getFirmaTaraDetinatoareApp());
        medicament.setAmbalaj(source.getAmbalaj());
        return medicament;
    }
}