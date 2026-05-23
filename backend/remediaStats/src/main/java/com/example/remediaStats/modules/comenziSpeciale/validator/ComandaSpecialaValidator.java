package com.example.remediaStats.modules.comenziSpeciale.validator;

import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.enums.EnumStatusComanda;
import org.springframework.stereotype.Component;

/**
 * Validator pentru comenzile speciale.
 */
@Component
public class ComandaSpecialaValidator {

    public void validateStatusTransition(EnumStatusComanda currentStatus, EnumStatusComanda nextStatus) {
        if (currentStatus == nextStatus) {
            throw new ValidationException("Noul status trebuie sa fie diferit de cel curent");
        }
    }

    public void validateCanDelete(EnumStatusComanda status) {
        if (status == EnumStatusComanda.RECEPTIONAT || status == EnumStatusComanda.RIDICAT) {
            throw new ValidationException("Nu se poate sterge o comanda speciala aflata in farmacie sau ridicata");
        }
    }
}
