package com.example.remediaStats.modules.comenziNormale.validator;

import com.example.remediaStats.enums.EnumStatusComanda;
import com.example.remediaStats.common.exception.ValidationException;
import org.springframework.stereotype.Component;

/**
 * Validator pentru ComandaNormala cu logica de business
 */
@Component
public class ComandaNormalaValidator {
    
    /**
     * Validează tranzițiile de status permise
     * PROPUSA -> NECOMANDAT -> COMANDAT -> RECEPTIONAT
     */
    public void validateStatusTransition(EnumStatusComanda statusVechi, EnumStatusComanda statusNou) {
        if (statusVechi == statusNou) {
            throw new ValidationException("Noul status trebuie să fie diferit de cel curent", "SAME_STATUS");
        }
        
        // Permitem tranzițiile în ambele direcții pentru flexibilitate
        // dar putem adauga restricții mai specifice dacă e nevoie
    }
    
    /**
     * Validează dacă o comandă poate fi ștearsă
     */
    public void validateCanDelete(EnumStatusComanda status) {
        // De exemplu, pot restricționa ștergerea pentru comenzi în anumite statusuri
        if (status == EnumStatusComanda.RECEPTIONAT) {
            throw new ValidationException("Nu se poate șterge o comandă receptionată", "CANNOT_DELETE_RECEIVED");
        }
    }
}
