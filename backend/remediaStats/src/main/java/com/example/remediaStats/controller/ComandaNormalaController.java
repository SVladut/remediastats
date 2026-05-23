package com.example.remediaStats.controller;

import com.example.remediaStats.DTO.comenziNormale.ComandaNormalaResponse;
import com.example.remediaStats.DTO.comenziNormale.CreateComandaNormalaRequest;
import com.example.remediaStats.DTO.comenziNormale.UpdatePartialComandaNormalaRequest;
import com.example.remediaStats.DTO.comenziNormale.UpdateStatusComandaNormalaRequest;
import com.example.remediaStats.service.ComandaNormalaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comenzi-normale")
@CrossOrigin(origins = "*")
public class ComandaNormalaController {

    private final ComandaNormalaService comandaNormalaService;

    public ComandaNormalaController(ComandaNormalaService comandaNormalaService) {
        this.comandaNormalaService = comandaNormalaService;
    }

    @PostMapping
    public ResponseEntity<ComandaNormalaResponse> create(@RequestBody CreateComandaNormalaRequest request) {
        return ResponseEntity.ok(comandaNormalaService.create(request));
    }

    @GetMapping
    public ResponseEntity<List<ComandaNormalaResponse>> getAll() {
        return ResponseEntity.ok(comandaNormalaService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComandaNormalaResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(comandaNormalaService.getById(id));
    }

    @GetMapping("/user/{idUser}")
    public ResponseEntity<List<ComandaNormalaResponse>> getByUserId(@PathVariable Long idUser) {
        return ResponseEntity.ok(comandaNormalaService.getByUserId(idUser));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ComandaNormalaResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody UpdateStatusComandaNormalaRequest request
    ) {
        return ResponseEntity.ok(comandaNormalaService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        comandaNormalaService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ComandaNormalaResponse> patchUpdate(
            @PathVariable Long id,
            @RequestBody UpdatePartialComandaNormalaRequest request
    ) {
        return ResponseEntity.ok(comandaNormalaService.patchUpdate(id, request));
    }
}