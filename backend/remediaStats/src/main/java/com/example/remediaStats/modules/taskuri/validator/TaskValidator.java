package com.example.remediaStats.modules.taskuri.validator;

import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.model.User;
import com.example.remediaStats.modules.taskuri.dto.request.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.TaskFilterRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskRequest;
import com.example.remediaStats.modules.taskuri.model.Task;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Validator cu reguli de business pentru task-uri.
 */
@Component
public class TaskValidator {

    private static final Map<TaskStatus, Set<TaskStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(TaskStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(TaskStatus.DE_FACUT, EnumSet.of(TaskStatus.IN_LUCRU, TaskStatus.BLOCAT, TaskStatus.FINALIZAT, TaskStatus.ANULAT));
        ALLOWED_TRANSITIONS.put(TaskStatus.IN_LUCRU, EnumSet.of(TaskStatus.DE_FACUT, TaskStatus.BLOCAT, TaskStatus.FINALIZAT, TaskStatus.ANULAT));
        ALLOWED_TRANSITIONS.put(TaskStatus.BLOCAT, EnumSet.of(TaskStatus.DE_FACUT, TaskStatus.IN_LUCRU, TaskStatus.FINALIZAT, TaskStatus.ANULAT));
        ALLOWED_TRANSITIONS.put(TaskStatus.FINALIZAT, EnumSet.of(TaskStatus.DE_FACUT, TaskStatus.IN_LUCRU));
        ALLOWED_TRANSITIONS.put(TaskStatus.ANULAT, EnumSet.of(TaskStatus.DE_FACUT));
    }

    public void validateCreate(CreateTaskRequest request) {
        validateTitle(request.getTitle());
        validatePositiveId(request.getGestiuneId(), "ID-ul gestiunii este invalid");
        validatePositiveNullableId(request.getAssignedTo(), "ID-ul utilizatorului asignat este invalid");
        validatePositiveNullableId(request.getCreatedBy(), "ID-ul utilizatorului creator este invalid");
        validatePositiveNullableId(request.getComandaNormalaId(), "ID-ul comenzii normale este invalid");
        validatePositiveNullableId(request.getComandaSpecialaId(), "ID-ul comenzii speciale este invalid");
    }

    public void validateUpdate(UpdateTaskRequest request) {
        if (request.getTitle() != null) {
            validateTitle(request.getTitle());
        }
        validatePositiveNullableId(request.getAssignedTo(), "ID-ul utilizatorului asignat este invalid");
        validatePositiveNullableId(request.getGestiuneId(), "ID-ul gestiunii este invalid");
        validatePositiveNullableId(request.getUpdatedBy(), "ID-ul utilizatorului care actualizeaza este invalid");
        validatePositiveNullableId(request.getComandaNormalaId(), "ID-ul comenzii normale este invalid");
        validatePositiveNullableId(request.getComandaSpecialaId(), "ID-ul comenzii speciale este invalid");
    }

    public void validateFilter(TaskFilterRequest filter) {
        validatePositiveNullableId(filter.getAssignedTo(), "ID-ul utilizatorului pentru filtrare este invalid");
        validatePositiveNullableId(filter.getGestiuneId(), "ID-ul gestiunii pentru filtrare este invalid");

        if (filter.getDueDateFrom() != null && filter.getDueDateTo() != null
                && filter.getDueDateFrom().isAfter(filter.getDueDateTo())) {
            throw new ValidationException("Intervalul de scadenta este invalid");
        }
    }

    public void validateStatusTransition(TaskStatus currentStatus, TaskStatus nextStatus) {
        if (currentStatus == nextStatus) {
            throw new ValidationException("Noul status trebuie sa fie diferit de statusul curent");
        }

        Set<TaskStatus> nextAllowedStatuses = ALLOWED_TRANSITIONS.getOrDefault(currentStatus, EnumSet.noneOf(TaskStatus.class));
        if (!nextAllowedStatuses.contains(nextStatus)) {
            throw new ValidationException(
                    "Tranzitia statusului task-ului nu este permisa: " + currentStatus + " -> " + nextStatus
            );
        }
    }

    public void validateCanDelete(Task task) {
        if (TaskStatus.FINALIZAT.equals(task.getStatus())) {
            throw new ValidationException("Nu se poate sterge un task finalizat");
        }
    }

    public void validateUserExists(Long userId, User user, String fieldName) {
        if (userId != null && user == null) {
            throw new ValidationException(fieldName, "Utilizatorul nu exista");
        }
    }

    private void validateTitle(String title) {
        if (title == null || title.trim().isBlank()) {
            throw new ValidationException("Titlul taskului este obligatoriu");
        }
    }

    private void validatePositiveId(Long value, String message) {
        if (value == null || value <= 0) {
            throw new ValidationException(message);
        }
    }

    private void validatePositiveNullableId(Long value, String message) {
        if (value != null && value <= 0) {
            throw new ValidationException(message);
        }
    }
}
