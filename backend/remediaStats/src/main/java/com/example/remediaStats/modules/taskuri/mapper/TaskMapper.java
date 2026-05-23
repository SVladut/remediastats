package com.example.remediaStats.modules.taskuri.mapper;

import com.example.remediaStats.modules.taskuri.dto.request.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.response.TaskResponse;
import com.example.remediaStats.modules.taskuri.model.Task;
import org.springframework.stereotype.Component;

/**
 * Mapper pentru Task.
 */
@Component
public class TaskMapper {

    public Task toEntity(CreateTaskRequest request) {
        if (request == null) {
            return null;
        }

        Task entity = new Task();
        entity.setTitle(normalize(request.getTitle()));
        entity.setDescription(normalizeNullable(request.getDescription()));
        entity.setStatus(request.getStatus());
        entity.setPriority(request.getPriority());
        entity.setDueDate(request.getDueDate());
        entity.setAssignedTo(request.getAssignedTo());
        entity.setGestiuneId(request.getGestiuneId());
        entity.setComandaNormalaId(request.getComandaNormalaId());
        entity.setComandaSpecialaId(request.getComandaSpecialaId());
        entity.setObservatii(normalizeNullable(request.getObservatii()));
        entity.setCreatedBy(request.getCreatedBy());
        return entity;
    }

    public void updateEntity(UpdateTaskRequest request, Task entity) {
        if (request == null || entity == null) {
            return;
        }

        if (request.getTitle() != null) {
            entity.setTitle(normalize(request.getTitle()));
        }
        if (request.getDescription() != null) {
            entity.setDescription(normalizeNullable(request.getDescription()));
        }
        if (request.getPriority() != null) {
            entity.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            entity.setDueDate(request.getDueDate());
        }
        if (request.getAssignedTo() != null) {
            entity.setAssignedTo(request.getAssignedTo());
        }
        if (request.getGestiuneId() != null) {
            entity.setGestiuneId(request.getGestiuneId());
        }
        if (request.getComandaNormalaId() != null) {
            entity.setComandaNormalaId(request.getComandaNormalaId());
        }
        if (request.getComandaSpecialaId() != null) {
            entity.setComandaSpecialaId(request.getComandaSpecialaId());
        }
        if (request.getObservatii() != null) {
            entity.setObservatii(normalizeNullable(request.getObservatii()));
        }
        if (request.getUpdatedBy() != null) {
            entity.setUpdatedBy(request.getUpdatedBy());
        }
    }

    public TaskResponse toResponse(Task entity) {
        if (entity == null) {
            return null;
        }

        TaskResponse response = new TaskResponse();
        response.setId(entity.getId());
        response.setTitle(entity.getTitle());
        response.setDescription(entity.getDescription());
        response.setStatus(entity.getStatus());
        response.setPriority(entity.getPriority());
        response.setDueDate(entity.getDueDate());
        response.setFinalizat(entity.getFinalizat());
        response.setAssignedTo(entity.getAssignedTo());
        response.setGestiuneId(entity.getGestiuneId());
        response.setComandaNormalaId(entity.getComandaNormalaId());
        response.setComandaSpecialaId(entity.getComandaSpecialaId());
        response.setObservatii(entity.getObservatii());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        response.setCreatedBy(entity.getCreatedBy());
        response.setUpdatedBy(entity.getUpdatedBy());
        return response;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
