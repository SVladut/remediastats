package com.example.remediaStats.modules.nomenclator.validator;

import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.modules.nomenclator.model.Medicament;
import org.springframework.stereotype.Component;

/**
 * Validator pentru medicamente
 */
@Component
public class MedicamentValidator {

    /**
     * Validează unui medicament
     */
    public void validate(Medicament medicament) {
        if (medicament == null) {
            throw new ValidationException("Medicamentul este null", "INVALID_MEDICAMENT");
        }
        
        if (medicament.getCim() == null || medicament.getCim().isBlank()) {
            throw new ValidationException("CIM-ul medicamentului este obligatoriu", "INVALID_CIM");
        }
        
        if (medicament.getDenumireComerciala() == null || medicament.getDenumireComerciala().isBlank()) {
            throw new ValidationException("Denumirea comercială este obligatorie", "INVALID_DENOMINARE");
        }
    }
}
