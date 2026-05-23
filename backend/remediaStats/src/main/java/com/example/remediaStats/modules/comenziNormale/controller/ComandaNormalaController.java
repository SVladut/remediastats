package com.example.remediaStats.modules.comenziNormale.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.common.response.ApiResponse;
import com.example.remediaStats.modules.comenziNormale.dto.request.CreateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.request.UpdateComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.request.UpdateStatusComandaNormalaRequest;
import com.example.remediaStats.modules.comenziNormale.dto.response.ComandaNormalaResponse;
import com.example.remediaStats.modules.comenziNormale.service.ComandaNormalaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller pentru comenzi normale
 * Responsabilități: routing web, validare request, invocare service, formatting response
 */
@RestController
@RequestMapping(AppConstants.API_COMENZI_NORMALE)
@CrossOrigin(origins = "*")
public class ComandaNormalaController {

    private final ComandaNormalaService service;

    public ComandaNormalaController(ComandaNormalaService service) {
        this.service = service;
    }

    /**
     * POST /api/comenzi-normale - Creează o nouă comandă normală
     */
    @PostMapping
    public ResponseEntity<ApiResponse<ComandaNormalaResponse>> create(
            @Valid @RequestBody CreateComandaNormalaRequest request) {
        ComandaNormalaResponse response = service.create(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.created(response));
    }

    /**
     * GET /api/comenzi-normale - Obține toate comenzile normale
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<ComandaNormalaResponse>>> getAll() {
        List<ComandaNormalaResponse> responses = service.getAll();
        return ResponseEntity.ok(ApiResponse.ok(responses, "Comenzi normale preluate cu succes"));
    }

    /**
     * GET /api/comenzi-normale/{id} - Obține o comandă normală după ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ComandaNormalaResponse>> getById(@PathVariable Long id) {
        ComandaNormalaResponse response = service.getById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    /**
     * GET /api/comenzi-normale/user/{idUser} - Obține comenzi normale după ID utilizator
     */
    @GetMapping("/user/{idUser}")
    public ResponseEntity<ApiResponse<List<ComandaNormalaResponse>>> getByUserId(@PathVariable Long idUser) {
        List<ComandaNormalaResponse> responses = service.getByUserId(idUser);
        return ResponseEntity.ok(ApiResponse.ok(responses, "Comenzi normale ale utilizatorului preluate cu succes"));
    }

    /**
     * PATCH /api/comenzi-normale/{id} - Actualizează parțial o comandă normală
     */
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<ComandaNormalaResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComandaNormalaRequest request) {
        ComandaNormalaResponse response = service.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Comanda normală actualizată cu succes"));
    }

    /**
     * PUT /api/comenzi-normale/{id}/status - Schimbă statusul unei comenzi normale
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ComandaNormalaResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusComandaNormalaRequest request) {
        ComandaNormalaResponse response = service.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Status schimbat cu succes"));
    }

    /**
     * DELETE /api/comenzi-normale/{id} - Șterge o comandă normală
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
