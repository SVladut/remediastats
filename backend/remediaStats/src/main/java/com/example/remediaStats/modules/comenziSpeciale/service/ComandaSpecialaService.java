package com.example.remediaStats.modules.comenziSpeciale.service;

import com.example.remediaStats.common.exception.ResourceNotFoundException;
import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.CreateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.UpdateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.UpdateStatusComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.response.ComandaSpecialaResponse;
import com.example.remediaStats.modules.comenziSpeciale.mapper.ComandaSpecialaMapper;
import com.example.remediaStats.modules.comenziSpeciale.model.ComandaSpeciala;
import com.example.remediaStats.modules.comenziSpeciale.repository.ComandaSpecialaRepository;
import com.example.remediaStats.modules.comenziSpeciale.validator.ComandaSpecialaValidator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Serviciu pentru comenzile speciale.
 */
@Service
@Transactional
public class ComandaSpecialaService {

    private final ComandaSpecialaRepository repository;
    private final ComandaSpecialaMapper mapper;
    private final ComandaSpecialaValidator validator;

    public ComandaSpecialaService(
            ComandaSpecialaRepository repository,
            ComandaSpecialaMapper mapper,
            ComandaSpecialaValidator validator
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
    }

    public ComandaSpecialaResponse create(CreateComandaSpecialaRequest request) {
        ComandaSpeciala entity = mapper.toEntity(request);
        applyInitialStatusLogic(entity);
        return mapper.toResponse(repository.save(entity));
    }

    public List<ComandaSpecialaResponse> getAll(
            Long idUser,
            EnumStatusComanda status,
            EnumUrgenta urgenta,
            String search,
            String sortBy,
            String sortOrder
    ) {
        List<ComandaSpeciala> results = repository.search(idUser, status, urgenta, search);
        results.sort(buildComparator(sortBy, sortOrder));
        return results.stream().map(mapper::toResponse).toList();
    }

    public ComandaSpecialaResponse getById(Long id) {
        ComandaSpeciala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda speciala", id));
        return mapper.toResponse(entity);
    }

    public List<ComandaSpecialaResponse> getByUserId(Long idUser) {
        if (idUser == null || idUser <= 0) {
            throw new ValidationException("ID utilizator invalid");
        }
        return getAll(idUser, null, null, null, "dataPropunere", "desc");
    }

    public ComandaSpecialaResponse update(Long id, UpdateComandaSpecialaRequest request) {
        ComandaSpeciala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda speciala", id));

        mapper.updateEntity(request, entity);
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        return mapper.toResponse(repository.save(entity));
    }

    public ComandaSpecialaResponse updateStatus(Long id, UpdateStatusComandaSpecialaRequest request) {
        ComandaSpeciala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda speciala", id));

        EnumStatusComanda currentStatus = entity.getStatusComanda();
        EnumStatusComanda nextStatus = request.getStatusComanda();
        validator.validateStatusTransition(currentStatus, nextStatus);
        applyStatusTransitionLogic(entity, nextStatus);

        return mapper.toResponse(repository.save(entity));
    }

    public void delete(Long id) {
        ComandaSpeciala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda speciala", id));
        validator.validateCanDelete(entity.getStatusComanda());
        repository.delete(entity);
    }

    private void applyInitialStatusLogic(ComandaSpeciala entity) {
        if (entity.getStatusComanda() == null) {
            entity.setStatusComanda(EnumStatusComanda.NECOMANDAT);
        }

        if (entity.getDataPropunere() == null) {
            entity.setDataPropunere(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }

        if (entity.getStatusComanda() == EnumStatusComanda.COMANDAT && entity.getDataComanda() == null) {
            entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }

        if (entity.getStatusComanda() == EnumStatusComanda.RECEPTIONAT
                || entity.getStatusComanda() == EnumStatusComanda.RIDICAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            if (entity.getDataReceptionare() == null) {
                entity.setDataReceptionare(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
        }
    }

    private void applyStatusTransitionLogic(ComandaSpeciala entity, EnumStatusComanda nextStatus) {
        if (entity.getDataPropunere() == null) {
            entity.setDataPropunere(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }

        if (nextStatus == EnumStatusComanda.NECOMANDAT) {
            entity.setDataComanda(null);
            entity.setDataReceptionare(null);
        }

        if (nextStatus == EnumStatusComanda.COMANDAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            entity.setDataReceptionare(null);
        }

        if (nextStatus == EnumStatusComanda.RECEPTIONAT || nextStatus == EnumStatusComanda.RIDICAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            if (entity.getDataReceptionare() == null) {
                entity.setDataReceptionare(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
        }

        entity.setStatusComanda(nextStatus);
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
    }

    private Comparator<ComandaSpeciala> buildComparator(String sortBy, String sortOrder) {
        String normalizedSortBy = sortBy == null ? "dataPropunere" : sortBy.trim();
        Comparator<ComandaSpeciala> comparator;

        comparator = switch (normalizedSortBy) {
            case "patient", "numePacient", "name" ->
                    Comparator.comparing(item -> safe(item.getNumePacient()));
            case "medicament", "denumireComerciala", "medicine" ->
                    Comparator.comparing(item -> safe(item.getDenumireComerciala()));
            case "telefon", "phone" ->
                    Comparator.comparing(item -> safe(item.getTelefon()));
            case "cantitate", "qty" ->
                    Comparator.comparing(item -> item.getCantitate() == null ? 0 : item.getCantitate());
            case "status", "statusComanda" ->
                    Comparator.comparing(item -> item.getStatusComanda() == null ? "" : item.getStatusComanda().name());
            case "urgenta" ->
                    Comparator.comparing(item -> item.getUrgenta() == null ? "" : item.getUrgenta().name());
            case "updatedAt" ->
                    Comparator.comparing(item -> item.getUpdatedAt() == null ? LocalDateTime.MIN : item.getUpdatedAt());
            default ->
                    Comparator.comparing(item -> item.getDataPropunere() == null ? LocalDateTime.MIN : item.getDataPropunere());
        };

        if (!"asc".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }

        return comparator;
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
