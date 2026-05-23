package com.example.remediaStats.modules.gestiuni.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.common.response.ApiResponse;
import com.example.remediaStats.modules.gestiuni.dto.request.CreateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.request.UpdateGestiuneRequest;
import com.example.remediaStats.modules.gestiuni.dto.response.GestiuneResponse;
import com.example.remediaStats.modules.gestiuni.service.GestiuneService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller pentru gestiuni (depozite/locuri de stocare)
 * Responsabilități: routing web, validare request, invocare service, formatting response
 */
@RestController
@RequestMapping(AppConstants.API_GESTIUNI)
@CrossOrigin(origins = "*")
public class GestiuneController {

    private final GestiuneService service;

    public GestiuneController(GestiuneService service) {
        this.service = service;
    }

    /**
     * POST /api/gestiuni - Creeaza o nouă gestiune
     */
    @PostMapping
    public ResponseEntity<ApiResponse<GestiuneResponse>> create(
            @Valid @RequestBody CreateGestiuneRequest request) {
        GestiuneResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    /**
     * GET /api/gestiuni/{id} - Obține gestiune după ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<GestiuneResponse>> getById(@PathVariable Long id) {
        GestiuneResponse response = service.getById(id);
        return ResponseEntity.ok(ApiResponse.ok(response, "Gestiune preluată cu succes"));
    }

    /**
     * GET /api/gestiuni - Obține toate gestiunile
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<GestiuneResponse>>> getAll() {
        List<GestiuneResponse> responses = service.getAll();
        return ResponseEntity.ok(ApiResponse.ok(responses, "Gestiuni preluate cu succes"));
    }

    /**
     * GET /api/gestiuni/active - Obține gestiunile active
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<GestiuneResponse>>> getAllActive() {
        List<GestiuneResponse> responses = service.getAllActive();
        return ResponseEntity.ok(ApiResponse.ok(responses, "Gestiuni active preluate cu succes"));
    }

    /**
     * GET /api/gestiuni/search - Cauta gestiuni
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<GestiuneResponse>>> search(
            @RequestParam(required = false) String nume) {
        List<GestiuneResponse> responses = service.searchByNume(nume);
        return ResponseEntity.ok(ApiResponse.ok(responses, "Căutare gestiuni finalizată"));
    }

    /**
     * PUT /api/gestiuni - Actualizeaza o gestiune
     */
    @PutMapping
    public ResponseEntity<ApiResponse<GestiuneResponse>> update(
            @Valid @RequestBody UpdateGestiuneRequest request) {
        GestiuneResponse response = service.update(request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Gestiune actualizată cu succes"));
    }

    /**
     * DELETE /api/gestiuni/{id} - Șterge o gestiune
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Gestiune ștearsă cu succes"));
    }

    /**
     * PATCH /api/gestiuni/{id}/deactivate - Dezactiveaza o gestiune
     */
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<GestiuneResponse>> deactivate(@PathVariable Long id) {
        GestiuneResponse response = service.deactivate(id);
        return ResponseEntity.ok(ApiResponse.ok(response, "Gestiune dezactivată cu succes"));
    }
}
