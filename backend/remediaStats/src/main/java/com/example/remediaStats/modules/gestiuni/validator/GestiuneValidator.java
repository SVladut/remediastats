package com.example.remediaStats.modules.gestiuni.validator;

import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.modules.gestiuni.model.Gestiune;
import org.springframework.stereotype.Component;

/**
 * Validator pentru gestiuni
 */
@Component
public class GestiuneValidator {

    /**
     * Validează o gestiune
     */
    public void validate(Gestiune gestiune) {
        if (gestiune == null) {
            throw new ValidationException("Gestiunea este null", "INVALID_GESTIUNE");
        }
        
        if (gestiune.getNume() == null || gestiune.getNume().isBlank()) {
            throw new ValidationException("Numele gestiunii este obligatoriu", "INVALID_NUME");
        }
        
        if (gestiune.getCod() == null || gestiune.getCod().isBlank()) {
            throw new ValidationException("Codul gestiunii este obligatoriu", "INVALID_COD");
        }
    }
}
