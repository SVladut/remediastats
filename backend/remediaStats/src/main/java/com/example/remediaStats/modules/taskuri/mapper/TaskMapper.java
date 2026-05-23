package com.example.remediaStats.modules.taskuri.mapper;

import org.springframework.stereotype.Component;
import com.example.remediaStats.modules.taskuri.model.Task;
import com.example.remediaStats.modules.taskuri.dto.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.TaskResponse;

@Component
public class TaskMapper {

    public Task toEntity(CreateTaskRequest request) {
        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setAssignedTo(request.getAssignedTo());
        task.setGestiuneId(request.getGestiuneId());
        task.setComandaNormalaId(request.getComandaNormalaId());
        task.setComienzaSpecialaId(request.getComienzaSpecialaId());
        return task;
    }

    public TaskResponse toResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus());
        response.setPriority(task.getPriority());
        response.setDueDate(task.getDueDate());
        response.setAssignedTo(task.getAssignedTo());
        response.setGestiuneId(task.getGestiuneId());
        response.setComandaNormalaId(task.getComandaNormalaId());
        response.setComienzaSpecialaId(task.getComienzaSpecialaId());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());
        response.setCreatedBy(task.getCreatedBy());
        response.setUpdatedBy(task.getUpdatedBy());
        return response;
    }
}
