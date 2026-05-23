package com.example.remediaStats.modules.nomenclator.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.common.response.ApiResponse;
import com.example.remediaStats.modules.nomenclator.dto.response.MedicamentResponse;
import com.example.remediaStats.modules.nomenclator.service.NomenclatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * Controller pentru nomenclator (lista medicamentelor)
 * Responsabilități: routing web, validare request, invocare service, formatting response
 */
@RestController
@RequestMapping(AppConstants.API_NOMENCLATOR)
@CrossOrigin(origins = "*")
public class NomenclatorController {

    private final NomenclatorService service;

    public NomenclatorController(NomenclatorService service) {
        this.service = service;
    }

    /**
     * GET /api/nomenclator - Obține toate medicamentele
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<MedicamentResponse>>> getAll() {
        List<MedicamentResponse> medicaments = service.getAll();
        return ResponseEntity.ok(ApiResponse.ok(medicaments, "Nomenclator preluate cu succes"));
    }

    /**
     * GET /api/nomenclator/search - Căutare medicamente după cuvânt-cheie
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MedicamentResponse>>> search(
            @RequestParam(required = false) String keyword) {
        List<MedicamentResponse> medicaments = service.search(keyword);
        return ResponseEntity.ok(ApiResponse.ok(medicaments, "Căutare medicamente finalizată"));
    }

    /**
     * GET /api/nomenclator/{cim} - Obține medicament după CIM
     */
    @GetMapping("/{cim}")
    public ResponseEntity<ApiResponse<?>> getByCim(@PathVariable String cim) {
        Optional<MedicamentResponse> medicament = service.searchByCim(cim);
        if (medicament.isPresent()) {
            return ResponseEntity.ok(ApiResponse.ok(medicament.get(), "Medicament găsit"));
        }
        return ResponseEntity.ok(ApiResponse.error("Medicamentul nu a fost găsit", 404));
    }
}
