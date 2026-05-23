package com.example.remediaStats.modules.taskuri.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.extern.slf4j.Slf4j;
import com.example.remediaStats.modules.taskuri.model.Task;
import com.example.remediaStats.modules.taskuri.repository.TaskRepository;
import com.example.remediaStats.modules.taskuri.dto.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.TaskResponse;
import com.example.remediaStats.modules.taskuri.mapper.TaskMapper;
import com.example.remediaStats.common.exception.ResourceNotFoundException;
import com.example.remediaStats.common.exception.ValidationException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public TaskResponse create(CreateTaskRequest request) {
        log.info("Creating new task: {}", request.getTitle());
        
        validateCreateRequest(request);
        
        Task task = taskMapper.toEntity(request);
        task = taskRepository.save(task);
        
        log.info("Task created successfully with ID: {}", task.getId());
        return taskMapper.toResponse(task);
    }

    public TaskResponse getById(Long id) {
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        return taskMapper.toResponse(task);
    }

    public List<TaskResponse> getAll() {
        return taskRepository.findAll()
            .stream()
            .map(taskMapper::toResponse)
            .collect(Collectors.toList());
    }

    public List<TaskResponse> getByStatus(String status) {
        return taskRepository.findByStatus(status)
            .stream()
            .map(taskMapper::toResponse)
            .collect(Collectors.toList());
    }

    public List<TaskResponse> getByGestiune(Long gestiuneId) {
        return taskRepository.findByGestiuneId(gestiuneId)
            .stream()
            .map(taskMapper::toResponse)
            .collect(Collectors.toList());
    }

    public TaskResponse update(Long id, CreateTaskRequest request) {
        log.info("Updating task with ID: {}", id);
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(request.getPriority());
        task.setDueDate(request.getDueDate());
        task.setAssignedTo(request.getAssignedTo());
        
        task = taskRepository.save(task);
        
        log.info("Task updated successfully: {}", id);
        return taskMapper.toResponse(task);
    }

    public TaskResponse updateStatus(Long id, String newStatus) {
        log.info("Updating task status to: {} for task ID: {}", newStatus, id);
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        
        validateStatusTransition(task.getStatus(), newStatus);
        
        task.setStatus(newStatus);
        task = taskRepository.save(task);
        
        return taskMapper.toResponse(task);
    }

    public void delete(Long id) {
        log.info("Deleting task with ID: {}", id);
        
        Task task = taskRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        
        taskRepository.delete(task);
        
        log.info("Task deleted successfully: {}", id);
    }

    private void validateCreateRequest(CreateTaskRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ValidationException("title", "Titlul este obligatoriu");
        }
        
        if (request.getPriority() == null) {
            throw new ValidationException("priority", "Prioritatea este obligatorie");
        }
    }

    private void validateStatusTransition(String currentStatus, String newStatus) {
        // Validate logical status transitions
        if ("FINALIZAT".equals(currentStatus) && !"FINALIZAT".equals(newStatus)) {
            throw new ValidationException("status", "Nu puteți modifica statusul unui task finalizat");
        }
    }
}
