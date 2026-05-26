package com.example.remediaStats.modules.taskuri.service;

import com.example.remediaStats.common.exception.ResourceNotFoundException;
import com.example.remediaStats.common.exception.ValidationException;
import com.example.remediaStats.model.User;
import com.example.remediaStats.modules.auth.repository.UserRepository;
import com.example.remediaStats.modules.gestiuni.model.Gestiune;
import com.example.remediaStats.modules.gestiuni.repository.GestiuneRepository;
import com.example.remediaStats.modules.taskuri.dto.request.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.TaskFilterRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskStatusRequest;
import com.example.remediaStats.modules.taskuri.dto.response.TaskResponse;
import com.example.remediaStats.modules.taskuri.dto.response.TaskSummaryResponse;
import com.example.remediaStats.modules.taskuri.mapper.TaskMapper;
import com.example.remediaStats.modules.taskuri.model.Task;
import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import com.example.remediaStats.modules.taskuri.repository.TaskRepository;
import com.example.remediaStats.modules.taskuri.validator.TaskValidator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Service pentru task-uri.
 */
@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;
    private final TaskMapper mapper;
    private final TaskValidator validator;
    private final UserRepository userRepository;
    private final GestiuneRepository gestiuneRepository;

    public TaskService(
            TaskRepository repository,
            TaskMapper mapper,
            TaskValidator validator,
            UserRepository userRepository,
            GestiuneRepository gestiuneRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.validator = validator;
        this.userRepository = userRepository;
        this.gestiuneRepository = gestiuneRepository;
    }

    public TaskResponse create(CreateTaskRequest request) {
        validator.validateCreate(request);
        validateRelatedEntities(request.getAssignedTo(), request.getCreatedBy(), null, request.getGestiuneId());

        Task entity = mapper.toEntity(request);
        if (entity.getStatus() == null) {
            entity.setStatus(TaskStatus.DE_FACUT);
        }
        entity.setCreatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        entity.syncFinalizatWithStatus();

        Task saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    public TaskResponse getById(Long id) {
        return mapper.toResponse(getEntityById(id));
    }

    public List<TaskResponse> getAll(TaskFilterRequest filter) {
        validator.validateFilter(filter);

        List<Task> results = repository.search(
                filter.getStatus(),
                filter.getPriority(),
                filter.getAssignedTo(),
                filter.getGestiuneId(),
                filter.getFinalizat(),
                filter.getDueDateFrom(),
                filter.getDueDateTo(),
                normalizeSearch(filter.getSearch()),
                Boolean.TRUE.equals(filter.getOverdue()),
                LocalDate.now()
        );

        results.sort(buildComparator(filter.getSortBy(), filter.getSortOrder()));
        return results.stream().map(mapper::toResponse).toList();
    }

    public List<TaskResponse> getByStatus(TaskStatus status) {
        return repository.findByStatus(status).stream()
                .sorted(buildComparator("createdAt", "desc"))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getByPriority(TaskPriority priority) {
        return repository.findByPriority(priority).stream()
                .sorted(buildComparator("createdAt", "desc"))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getByUserId(Long userId) {
        validateUserId(userId);
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilizator", userId));

        return repository.findByAssignedTo(userId).stream()
                .sorted(buildComparator("createdAt", "desc"))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getByGestiuneId(Long gestiuneId) {
        validateGestiuneId(gestiuneId);
        gestiuneRepository.findById(gestiuneId)
                .orElseThrow(() -> new ResourceNotFoundException("Gestiune", gestiuneId));

        return repository.findByGestiuneId(gestiuneId).stream()
                .sorted(buildComparator("createdAt", "desc"))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getOpenTasks() {
        return repository.findByFinalizatFalse().stream()
                .sorted(buildComparator("dueDate", "asc"))
                .map(mapper::toResponse)
                .toList();
    }

    public List<TaskResponse> getOverdueTasks() {
        return repository.findByFinalizatFalseAndDueDateBefore(LocalDate.now()).stream()
                .sorted(buildComparator("dueDate", "asc"))
                .map(mapper::toResponse)
                .toList();
    }

    public TaskSummaryResponse getSummary(TaskFilterRequest filter) {
        List<TaskResponse> items = getAll(filter);

        TaskSummaryResponse summary = new TaskSummaryResponse();
        summary.setTotal(items.size());
        summary.setDeschise(items.stream().filter(item -> TaskStatus.DE_FACUT.equals(item.getStatus())).count());
        summary.setInLucru(items.stream().filter(item -> TaskStatus.IN_LUCRU.equals(item.getStatus())).count());
        summary.setFinalizate(items.stream().filter(item -> Boolean.TRUE.equals(item.getFinalizat())).count());
        summary.setBlocate(items.stream().filter(item -> TaskStatus.BLOCAT.equals(item.getStatus())).count());
        summary.setAnulate(items.stream().filter(item -> TaskStatus.ANULAT.equals(item.getStatus())).count());
        summary.setIntarziate(items.stream()
                .filter(item -> Boolean.FALSE.equals(item.getFinalizat()))
                .filter(item -> item.getDueDate() != null && item.getDueDate().isBefore(LocalDate.now()))
                .count());
        return summary;
    }

    public TaskResponse update(Long id, UpdateTaskRequest request) {
        validator.validateUpdate(request);

        Task entity = getEntityById(id);
        validateRelatedEntities(request.getAssignedTo(), null, request.getUpdatedBy(), request.getGestiuneId());

        mapper.updateEntity(request, entity);
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        entity.syncFinalizatWithStatus();

        Task updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    public TaskResponse updateStatus(Long id, UpdateTaskStatusRequest request) {
        Task entity = getEntityById(id);

        if (request.getUpdatedBy() != null) {
            User updatedBy = userRepository.findById(request.getUpdatedBy()).orElse(null);
            validator.validateUserExists(request.getUpdatedBy(), updatedBy, "updatedBy");
            entity.setUpdatedBy(request.getUpdatedBy());
        }

        validator.validateStatusTransition(entity.getStatus(), request.getStatus());
        entity.setStatus(request.getStatus());
        entity.setUpdatedAt(LocalDateTime.now(ZoneId.of("Europe/Bucharest")));

        Task updated = repository.save(entity);
        return mapper.toResponse(updated);
    }

    public void delete(Long id) {
        Task entity = getEntityById(id);
        validator.validateCanDelete(entity);
        repository.delete(entity);
    }

    private Task getEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
    }

    private void validateRelatedEntities(Long assignedTo, Long createdBy, Long updatedBy, Long gestiuneId) {
        if (assignedTo != null) {
            User assignedUser = userRepository.findById(assignedTo).orElse(null);
            validator.validateUserExists(assignedTo, assignedUser, "assignedTo");
        }

        if (createdBy != null) {
            User creator = userRepository.findById(createdBy).orElse(null);
            validator.validateUserExists(createdBy, creator, "createdBy");
        }

        if (updatedBy != null) {
            User updater = userRepository.findById(updatedBy).orElse(null);
            validator.validateUserExists(updatedBy, updater, "updatedBy");
        }

        if (gestiuneId != null) {
            Gestiune gestiune = gestiuneRepository.findById(gestiuneId).orElse(null);
            if (gestiune == null) {
                throw new ResourceNotFoundException("Gestiune", gestiuneId);
            }
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new ValidationException("ID utilizator invalid");
        }
    }

    private void validateGestiuneId(Long gestiuneId) {
        if (gestiuneId == null || gestiuneId <= 0) {
            throw new ValidationException("ID gestiune invalid");
        }
    }

    private String normalizeSearch(String search) {
        return search == null ? null : search.trim();
    }

    private Comparator<Task> buildComparator(String sortBy, String sortOrder) {
        String normalizedSortBy = sortBy == null ? "createdAt" : sortBy.trim();
        Comparator<Task> comparator = switch (normalizedSortBy) {
            case "title" -> Comparator.comparing(item -> safe(item.getTitle()));
            case "priority" -> Comparator.comparing(item -> item.getPriority() == null ? "" : item.getPriority().name());
            case "status" -> Comparator.comparing(item -> item.getStatus() == null ? "" : item.getStatus().name());
            case "dueDate" -> Comparator.comparing(item -> item.getDueDate() == null ? LocalDate.MAX : item.getDueDate());
            case "updatedAt" -> Comparator.comparing(item -> item.getUpdatedAt() == null ? LocalDateTime.MIN : item.getUpdatedAt());
            case "assignedTo" -> Comparator.comparing(item -> item.getAssignedTo() == null ? Long.MAX_VALUE : item.getAssignedTo());
            case "gestiuneId" -> Comparator.comparing(item -> item.getGestiuneId() == null ? Long.MAX_VALUE : item.getGestiuneId());
            default -> Comparator.comparing(item -> item.getCreatedAt() == null ? LocalDateTime.MIN : item.getCreatedAt());
        };

        if (!"asc".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }

        return comparator;
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }
}
