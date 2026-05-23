package com.example.remediaStats.modules.comenziSpeciale.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.common.response.ApiResponse;
import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.enums.EnumUrgenta;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.CreateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.UpdateComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.request.UpdateStatusComandaSpecialaRequest;
import com.example.remediaStats.modules.comenziSpeciale.dto.response.ComandaSpecialaResponse;
import com.example.remediaStats.modules.comenziSpeciale.service.ComandaSpecialaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller pentru comenzile speciale.
 */
@RestController
@RequestMapping(AppConstants.API_COMENZI_SPECIALE)
@CrossOrigin(origins = "*")
public class ComandaSpecialaController {

    private final ComandaSpecialaService service;

    public ComandaSpecialaController(ComandaSpecialaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ComandaSpecialaResponse>> create(
            @Valid @RequestBody CreateComandaSpecialaRequest request
    ) {
        ComandaSpecialaResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ComandaSpecialaResponse>>> getAll(
            @RequestParam(required = false) Long idUser,
            @RequestParam(required = false) EnumStatusComanda status,
            @RequestParam(required = false) EnumUrgenta urgenta,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder
    ) {
        List<ComandaSpecialaResponse> responses = service.getAll(idUser, status, urgenta, search, sortBy, sortOrder);
        return ResponseEntity.ok(ApiResponse.ok(responses, "Comenzi speciale preluate cu succes"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComandaSpecialaResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(service.getById(id)));
    }

    @GetMapping("/user/{idUser}")
    public ResponseEntity<ApiResponse<List<ComandaSpecialaResponse>>> getByUserId(@PathVariable Long idUser) {
        List<ComandaSpecialaResponse> responses = service.getByUserId(idUser);
        return ResponseEntity.ok(ApiResponse.ok(responses, "Comenzi speciale ale utilizatorului preluate cu succes"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<ComandaSpecialaResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComandaSpecialaRequest request
    ) {
        ComandaSpecialaResponse response = service.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Comanda speciala actualizata cu succes"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ComandaSpecialaResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusComandaSpecialaRequest request
    ) {
        ComandaSpecialaResponse response = service.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Status comanda speciala actualizat cu succes"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
