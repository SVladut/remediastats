package com.example.remediaStats.modules.comenziNormale.service;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.common.exception.ResourceNotFoundException;
import com.example.remediaStats.model.ComandaNormala;
import com.example.remediaStats.modules.comenziNormale.dto.request.CreateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.request.UpdateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.request.UpdateStatusComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.response.ComandaNormalaResponse;
import com.example.remediaStats.modules.comenziNormale.mapper.ComandaNormalaMapper;
import com.example.remediaStats.modules.comenziNormale.validator.ComandaNormalaValidator;
import com.example.remediaStats.modules.comenziNormale.repository.ComandaNormalaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

/**
 * Serviciu pentru gestionarea comenzilor normale
 * Responsabilități: business logic, validări, tranzacții
 */
@Service
@Transactional
public class ComandaNormalaService {

    private final ComandaNormalaRepository repository;
    private final ComandaNormalaMapper mapper;
    private final ComandaNormalaValidator validator;

    public ComandaNormalaService(ComandaNormalaRepository repository,
                                ComandaNormalaMapper mapper,
                                ComandaNormalaValidator validator) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
    }

    /**
     * Creează o nouă comandă normală
     */
    public ComandaNormalaResponse create(CreateComandaNormalaRequest request) {
        ComandaNormala entity = mapper.toEntity(request);
        
        // Setează status implicit dacă nu este furnizat
        if (entity.getStatusComanda() == null) {
            entity.setStatusComanda(EnumStatusComanda.PROPUSA);
        }
        
        // Setează data propunerii
        if (entity.getDataPropunere() == null) {
            entity.setDataPropunere(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }
        
        // Pentru statusul COMANDAT, setează automat data comandei
        if (entity.getStatusComanda() == EnumStatusComanda.COMANDAT && entity.getDataComanda() == null) {
            entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }
        
        // Pentru statusul RECEPTIONAT, setează ambele date
        if (entity.getStatusComanda() == EnumStatusComanda.RECEPTIONAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            if (entity.getDataReceptionare() == null) {
                entity.setDataReceptionare(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
        }
        
        ComandaNormala saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    /**
     * Obține o comandă normală după ID
     */
    public ComandaNormalaResponse getById(Long id) {
        ComandaNormala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda normală", id));
        return mapper.toResponse(entity);
    }

    /**
     * Obține toate comenzile normale
     */
    public List<ComandaNormalaResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Obține comenzi normale după ID utilizator
     */
    public List<ComandaNormalaResponse> getByUserId(Long idUser) {
        return repository.findByIdUser(idUser)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Actualizează parțial o comandă normală
     */
    public ComandaNormalaResponse update(Long id, UpdateComandaNormalaRequest request) {
        ComandaNormala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda normală", id));
        
        mapper.updateEntity(request, entity);
        ComandaNormala updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    /**
     * Schimbă statusul unei comenzi normale cu logica de tranzitie
     */
    public ComandaNormalaResponse updateStatus(Long id, UpdateStatusComandaNormalaRequest request) {
        ComandaNormala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda normală", id));
        
        EnumStatusComanda statusVechi = entity.getStatusComanda();
        EnumStatusComanda statusNou = request.getStatusComanda();
        
        // Validează tranzitia
        validator.validateStatusTransition(statusVechi, statusNou);
        
        // Aplică logica de schimbare a statusului
        applyStatusTransitionLogic(entity, statusVechi, statusNou);
        
        entity.setStatusComanda(statusNou);
        ComandaNormala updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    /**
     * Șterge o comandă normală
     */
    public void delete(Long id) {
        ComandaNormala entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comanda normală", id));
        
        // Validează dacă poate fi ștearsă
        validator.validateCanDelete(entity.getStatusComanda());
        
        repository.delete(entity);
    }

    /**
     * Logica internă pentru tranzitii de status
     * Setează/golește dates și validează consistency
     */
    private void applyStatusTransitionLogic(ComandaNormala entity,
                                           EnumStatusComanda statusVechi,
                                           EnumStatusComanda statusNou) {
        // Asigură că dataPropunere este setată
        if (entity.getDataPropunere() == null) {
            entity.setDataPropunere(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        }
        
        // Tranzitie la NECOMANDAT: golește datele de comandă și receptionare
        if (statusNou == EnumStatusComanda.NECOMANDAT) {
            entity.setDataComanda(null);
            entity.setDataReceptionare(null);
        }
        
        // Tranzitie la COMANDAT: setează data comenzii
        if (statusNou == EnumStatusComanda.COMANDAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            // Dacă vine dintr-un status care are dataReceptionare, o golește
            if (statusVechi == EnumStatusComanda.RECEPTIONAT) {
                entity.setDataReceptionare(null);
            }
        }
        
        // Tranzitie la RECEPTIONAT: setează data receptionarii
        if (statusNou == EnumStatusComanda.RECEPTIONAT) {
            if (entity.getDataComanda() == null) {
                entity.setDataComanda(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
            if (entity.getDataReceptionare() == null) {
                entity.setDataReceptionare(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
            }
        }
    }
}
