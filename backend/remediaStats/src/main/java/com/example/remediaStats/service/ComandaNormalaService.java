package com.example.remediaStats.service;

import com.example.remediaStats.DTO.comenziNormale.ComandaNormalaResponse;
import com.example.remediaStats.DTO.comenziNormale.CreateComandaNormalaRequest;
import com.example.remediaStats.DTO.comenziNormale.UpdatePartialComandaNormalaRequest;
import com.example.remediaStats.DTO.comenziNormale.UpdateStatusComandaNormalaRequest;
import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.model.ComandaNormala;
import com.example.remediaStats.repo.ComandaNormalaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ComandaNormalaService {

    private final ComandaNormalaRepository comandaNormalaRepository;
    private final FirmaShortNameService firmaShortNameService;

    public ComandaNormalaService(ComandaNormalaRepository comandaNormalaRepository,
                                 FirmaShortNameService firmaShortNameService) {
        this.comandaNormalaRepository = comandaNormalaRepository;
        this.firmaShortNameService = firmaShortNameService;
    }



    public ComandaNormalaResponse getById(Long id) {
        ComandaNormala comanda = comandaNormalaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comanda nu a fost găsită cu id: " + id));

        return mapToResponse(comanda);
    }

    public List<ComandaNormalaResponse> getAll() {
        return comandaNormalaRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ComandaNormalaResponse> getByUserId(Long idUser) {
        return comandaNormalaRepository.findByIdUser(idUser)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ComandaNormalaResponse updateStatus(Long id, UpdateStatusComandaNormalaRequest request) {
        ComandaNormala comanda = comandaNormalaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comanda nu a fost găsită cu id: " + id));

        EnumStatusComanda statusVechi = comanda.getStatusComanda();
        EnumStatusComanda statusNou = request.getStatusComanda();

        if (statusNou == null) {
            throw new RuntimeException("Statusul nou nu poate fi null.");
        }

        if (comanda.getDataPropunere() == null) {
            comanda.setDataPropunere(LocalDateTime.now());
        }

        if (statusNou == EnumStatusComanda.NECOMANDAT) {
            comanda.setDataComanda(null);
            comanda.setDataReceptionare(null);
        }

        if (statusNou == EnumStatusComanda.COMANDAT) {
            if (comanda.getDataComanda() == null) {
                comanda.setDataComanda(LocalDateTime.now());
            }

            if (statusVechi == EnumStatusComanda.RECEPTIONAT) {
                comanda.setDataReceptionare(null);
            }
        }

        if (statusNou == EnumStatusComanda.RECEPTIONAT) {
            if (comanda.getDataComanda() == null) {
                comanda.setDataComanda(LocalDateTime.now());
            }

            if (comanda.getDataReceptionare() == null) {
                comanda.setDataReceptionare(LocalDateTime.now());
            }
        }

        comanda.setStatusComanda(statusNou);

        return mapToResponse(comandaNormalaRepository.save(comanda));
    }

    private ComandaNormalaResponse mapToResponse(ComandaNormala comanda) {
        ComandaNormalaResponse response = new ComandaNormalaResponse();

        response.setId(comanda.getId());
        response.setIdUser(comanda.getIdUser());
        response.setCim(comanda.getCim());
        response.setDenumireComerciala(comanda.getDenumireComerciala());
        response.setFormaFarmaceutica(comanda.getFormaFarmaceutica());
        response.setConcentratie(comanda.getConcentratie());
        response.setFirmaTaraDetinatoareApp(comanda.getFirmaTaraDetinatoareApp());
        response.setAmbalaj(comanda.getAmbalaj());
        response.setCantitate(comanda.getCantitate());
        response.setCantitateAi(comanda.getCantitateAi());
        response.setUrgenta(comanda.getUrgenta());
        response.setStatusComanda(comanda.getStatusComanda());
        response.setDataPropunere(comanda.getDataPropunere());
        response.setDataComanda(comanda.getDataComanda());
        response.setDataReceptionare(comanda.getDataReceptionare());

        return response;
    }

    public void delete(Long id) {
        ComandaNormala entity = comandaNormalaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comanda normală nu a fost găsită cu id: " + id));

        comandaNormalaRepository.delete(entity);
    }

    public ComandaNormalaResponse create(CreateComandaNormalaRequest request) {
        ComandaNormala comanda = new ComandaNormala();

        comanda.setIdUser(request.getIdUser());
        comanda.setCim(request.getCim());
        comanda.setDenumireComerciala(request.getDenumireComerciala());
        comanda.setFormaFarmaceutica(request.getFormaFarmaceutica());
        comanda.setConcentratie(request.getConcentratie());
        comanda.setFirmaTaraDetinatoareApp(request.getFirmaTaraDetinatoareApp());
        comanda.setAmbalaj(request.getAmbalaj());
        comanda.setCantitate(request.getCantitate());
        comanda.setCantitateAi(request.getCantitateAi());
        comanda.setUrgenta(request.getUrgenta());

        EnumStatusComanda status = request.getStatusComanda() != null
                ? request.getStatusComanda()
                : EnumStatusComanda.PROPUSA;

        comanda.setStatusComanda(status);

        if (comanda.getDataPropunere() == null) {
            comanda.setDataPropunere(LocalDateTime.now());
        }

        if (status == EnumStatusComanda.COMANDAT) {
            comanda.setDataComanda(LocalDateTime.now());
        }

        if (status == EnumStatusComanda.RECEPTIONAT) {
            comanda.setDataComanda(LocalDateTime.now());
            comanda.setDataReceptionare(LocalDateTime.now());
        }

        return mapToResponse(comandaNormalaRepository.save(comanda));
    }

    private void validateUpdateRequest(UpdateStatusComandaNormalaRequest request) {
        if (request == null) {
            throw new RuntimeException("Request-ul este obligatoriu.");
        }
        if (request.getStatusComanda() == null) {
            throw new RuntimeException("Statusul comenzii este obligatoriu.");
        }
    }

    private void mapCreateRequestToEntity(CreateComandaNormalaRequest request, ComandaNormala entity) {
        entity.setIdUser(request.getIdUser());
        entity.setDenumireComerciala(trimToNull(request.getDenumireComerciala()));
        entity.setFormaFarmaceutica(trimToNull(request.getFormaFarmaceutica()));
        entity.setConcentratie(trimToNull(request.getConcentratie()));
        entity.setFirmaTaraDetinatoareApp(trimToNull(request.getFirmaTaraDetinatoareApp()));
        entity.setAmbalaj(trimToNull(request.getAmbalaj()));
        entity.setCantitate(request.getCantitate());
        entity.setCantitateAi(request.getCantitateAi());
        entity.setUrgenta(request.getUrgenta());
        entity.setStatusComanda(request.getStatusComanda() != null ? request.getStatusComanda() : EnumStatusComanda.NECOMANDAT);
    }

    private void mapUpdateRequestToEntity(UpdateStatusComandaNormalaRequest request, ComandaNormala entity) {
        entity.setStatusComanda(request.getStatusComanda());
    }

    private ComandaNormalaResponse toResponse(ComandaNormala entity) {
        ComandaNormalaResponse response = new ComandaNormalaResponse();
        response.setId(entity.getId());
        response.setIdUser(entity.getIdUser());
        response.setDenumireComerciala(entity.getDenumireComerciala());
        response.setFormaFarmaceutica(entity.getFormaFarmaceutica());
        response.setConcentratie(entity.getConcentratie());
        response.setFirmaTaraDetinatoareApp(entity.getFirmaTaraDetinatoareApp());
        response.setFirmaTaraDetinatoareApp(firmaShortNameService.getShortName(entity.getFirmaTaraDetinatoareApp()));
        response.setAmbalaj(entity.getAmbalaj());
        response.setCantitate(entity.getCantitate());
        response.setCantitateAi(entity.getCantitateAi());
        response.setUrgenta(entity.getUrgenta());
        response.setStatusComanda(entity.getStatusComanda());
        return response;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }


    @Transactional
    public ComandaNormalaResponse patchUpdate(Long id, UpdatePartialComandaNormalaRequest request) {
        ComandaNormala comanda = comandaNormalaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comanda nu a fost găsită cu id: " + id));

        if (request.getCim() != null) {
            comanda.setCim(request.getCim());
        }
        if (request.getDenumireComerciala() != null) {
            comanda.setDenumireComerciala(request.getDenumireComerciala());
        }
        if (request.getFormaFarmaceutica() != null) {
            comanda.setFormaFarmaceutica(request.getFormaFarmaceutica());
        }
        if (request.getConcentratie() != null) {
            comanda.setConcentratie(request.getConcentratie());
        }
        if (request.getFirmaTaraDetinatoareApp() != null) {
            comanda.setFirmaTaraDetinatoareApp(request.getFirmaTaraDetinatoareApp());
        }
        if (request.getAmbalaj() != null) {
            comanda.setAmbalaj(request.getAmbalaj());
        }
        if (request.getCantitate() != null) {
            comanda.setCantitate(request.getCantitate());
        }
        if (request.getCantitateAi() != null) {
            comanda.setCantitateAi(request.getCantitateAi());
        }
        if (request.getUrgenta() != null) {
            comanda.setUrgenta(request.getUrgenta());
        }
        if (request.getDataPropunere() != null) {
            comanda.setDataPropunere(request.getDataPropunere());
        }
        if (request.getDataComanda() != null) {
            comanda.setDataComanda(request.getDataComanda());
        }
        if (request.getDataReceptionare() != null) {
            comanda.setDataReceptionare(request.getDataReceptionare());
        }

        return mapToResponse(comandaNormalaRepository.save(comanda));
    }
}