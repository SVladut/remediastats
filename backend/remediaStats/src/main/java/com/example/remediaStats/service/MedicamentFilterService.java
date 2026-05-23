package com.example.remediaStats.service;

import com.example.remediaStats.model.Medicament;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class MedicamentFilterService {

    private final ObjectMapper objectMapper;

    public MedicamentFilterService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void afiseazaDoarMedicamenteleCuCodValid() throws IOException {
        Set<String> coduriValide = citesteCoduriValideDinTxt("coduriValide.txt");
        Map<String, Medicament> toateMedicamentele = citesteJsonDinResources("nomenclator_by_cim.json");

        Map<String, Medicament> rezultate = toateMedicamentele.entrySet()
                .stream()
                .filter(entry -> coduriValide.contains(entry.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));

        rezultate.forEach((codCim, medicament) -> {
            System.out.println("Cod CIM: " + codCim);
            System.out.println("Denumire: " + medicament.getDenumireComerciala());
            System.out.println("Forma: " + medicament.getFormaFarmaceutica());
            System.out.println("Concentratie: " + medicament.getConcentratie());
            System.out.println("Ambalaj: " + medicament.getAmbalaj());
            System.out.println("----------------------------------");
        });
    }

    private Set<String> citesteCoduriValideDinTxt(String fileName) throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName);

        if (inputStream == null) {
            throw new RuntimeException("Nu am găsit fișierul în resources: " + fileName);
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

            return reader.lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty())
                    .collect(Collectors.toSet());
        }
    }

    private Map<String, Medicament> citesteJsonDinResources(String fileName) throws IOException {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream(fileName);

        if (inputStream == null) {
            throw new RuntimeException("Nu am găsit fișierul în resources: " + fileName);
        }

        return objectMapper.readValue(inputStream, new TypeReference<Map<String, Medicament>>() {});
    }
}