package com.example.remediaStats.modules.gestiuni.service;

import com.example.remediaStats.common.exception.ResourceNotFoundException;
import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.modules.gestiuni.dto.request.CreateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.request.UpdateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.response.GestiuneResponse;
import com.example.remediaStats.modules.gestiuni.mapper.GestiuneMapper;
import com.example.remediaStats.modules.gestiuni.model.Gestiune;
import com.example.remediaStats.modules.gestiuni.repository.GestiuneRepository;
import com.example.remediaStats.modules.gestiuni.validator.GestiuneValidator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Serviciu pentru gestionarea gestiunilor (depozite/locuri de stocare)
 * Responsabilități: business logic, validări, tranzacții
 */
@Service
@Transactional
public class GestiuneService {

    private final GestiuneRepository repository;
    private final GestiuneMapper mapper;
    private final GestiuneValidator validator;

    public GestiuneService(GestiuneRepository repository, GestiuneMapper mapper, GestiuneValidator validator) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
    }

    /**
     * Creeaza o nouă gestiune
     */
    public GestiuneResponse create(CreateGestiuneRequest request) {
        Gestiune entity = mapper.toEntity(request);
        validator.validate(entity);
        
        Gestiune saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    /**
     * Obține gestiune după ID
     */
    public GestiuneResponse getById(Long id) {
        Gestiune entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gestiune", id));
        return mapper.toResponse(entity);
    }

    /**
     * Obține toate gestiunile
     */
    public List<GestiuneResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Obține toate gestiunile active
     */
    public List<GestiuneResponse> getAllActive() {
        return repository.findByActivaTrue()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Caută gestiuni după nume
     */
    public List<GestiuneResponse> searchByNume(String nume) {
        if (nume == null || nume.isBlank()) {
            return List.of();
        }
        
        return repository.findByNumeContaining(nume)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Actualizeaza o gestiune
     */
    public GestiuneResponse update(UpdateGestiuneRequest request) {
        Gestiune entity = repository.findById(request.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Gestiune", request.getId()));
        
        mapper.updateEntity(request, entity);
        validator.validate(entity);
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        
        Gestiune updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    /**
     * Șterge o gestiune
     */
    public void delete(Long id) {
        Gestiune entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gestiune", id));
        repository.delete(entity);
    }

    /**
     * Dezactiveaza o gestiune
     */
    public GestiuneResponse deactivate(Long id) {
        Gestiune entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gestiune", id));
        entity.setActiva(false);
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        
        Gestiune updated = repository.save(entity);
        return mapper.toResponse(updated);
    }
}
