package com.example.remediaStats.controller;

import com.example.remediaStats.model.Medicament;
import com.example.remediaStats.service.NomenclatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nomenclator")
@CrossOrigin(origins = "*")
public class NomenclatorController {

    private final NomenclatorService nomenclatorService;

    public NomenclatorController(NomenclatorService nomenclatorService) {
        this.nomenclatorService = nomenclatorService;
    }

    @GetMapping
    public ResponseEntity<List<Medicament>> getAll() {
        return ResponseEntity.ok(nomenclatorService.getAll());
    }
}