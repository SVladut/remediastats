package com.example.remediaStats.service;

import com.example.remediaStats.DTO.deduplicate.FirmaDeduplicateDto;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FirmaShortNameService {

    private final ObjectMapper objectMapper;
    private final Map<String, String> companyToShortName = new HashMap<>();

    public FirmaShortNameService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @PostConstruct
    public void init() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream("firme_deduplicate.json")) {
            if (inputStream == null) {
                throw new RuntimeException("Nu am găsit fișierul firme_deduplicate.json în resources.");
            }

            List<FirmaDeduplicateDto> list = objectMapper.readValue(
                    inputStream,
                    new TypeReference<List<FirmaDeduplicateDto>>() {}
            );

            for (FirmaDeduplicateDto item : list) {
                if (item.getCompanyName() != null && item.getShortName() != null) {
                    companyToShortName.put(
                            normalize(item.getCompanyName()),
                            item.getShortName().trim()
                    );
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Eroare la încărcarea firmelor din firme_deduplicate.json", e);
        }
    }

    public String getShortName(String companyName) {
        if (companyName == null || companyName.isBlank()) {
            return "";
        }

        return companyToShortName.getOrDefault(
                normalize(companyName),
                companyName
        );
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase();
    }
}