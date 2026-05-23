package com.example.remediaStats.modules.taskuri.controller;

import com.example.remediaStats.common.constants.AppConstants;
import com.example.remediaStats.common.response.ApiResponse;
import com.example.remediaStats.modules.taskuri.dto.request.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.TaskFilterRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.request.UpdateTaskStatusRequest;
import com.example.remediaStats.modules.taskuri.dto.response.TaskResponse;
import com.example.remediaStats.modules.taskuri.dto.response.TaskSummaryResponse;
import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import com.example.remediaStats.modules.taskuri.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controller REST pentru task-uri.
 */
@RestController
@RequestMapping(AppConstants.API_TASKURI)
@CrossOrigin(origins = "*")
public class TaskController {

    private final TaskService service;

    public TaskController(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> create(@Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAll(@ModelAttribute TaskFilterRequest filter) {
        List<TaskResponse> response = service.getAll(filter);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri preluate cu succes"));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<TaskSummaryResponse>> getSummary(@ModelAttribute TaskFilterRequest filter) {
        TaskSummaryResponse response = service.getSummary(filter);
        return ResponseEntity.ok(ApiResponse.ok(response, "Sumar taskuri preluat cu succes"));
    }

    @GetMapping("/open")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getOpenTasks() {
        List<TaskResponse> response = service.getOpenTasks();
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri deschise preluate cu succes"));
    }

    @GetMapping("/overdue")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getOverdueTasks() {
        List<TaskResponse> response = service.getOverdueTasks();
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri intarziate preluate cu succes"));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByStatus(@PathVariable TaskStatus status) {
        List<TaskResponse> response = service.getByStatus(status);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri filtrate dupa status"));
    }

    @GetMapping("/priority/{priority}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByPriority(@PathVariable TaskPriority priority) {
        List<TaskResponse> response = service.getByPriority(priority);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri filtrate dupa prioritate"));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByUserId(@PathVariable Long userId) {
        List<TaskResponse> response = service.getByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri ale utilizatorului preluate cu succes"));
    }

    @GetMapping("/assigned/{userId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByAssignedTo(@PathVariable Long userId) {
        List<TaskResponse> response = service.getByUserId(userId);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri asignate utilizatorului preluate cu succes"));
    }

    @GetMapping("/gestiune/{gestiuneId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByGestiuneId(@PathVariable Long gestiuneId) {
        List<TaskResponse> response = service.getByGestiuneId(gestiuneId);
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri ale gestiunii preluate cu succes"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        TaskResponse response = service.getById(id);
        return ResponseEntity.ok(ApiResponse.ok(response, "Task preluat cu succes"));
    }

    @RequestMapping(path = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<ApiResponse<TaskResponse>> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskRequest request
    ) {
        TaskResponse response = service.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Task actualizat cu succes"));
    }

    @RequestMapping(path = "/{id}/status", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskStatusRequest request
    ) {
        TaskResponse response = service.updateStatus(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Status task actualizat cu succes"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.ok(ApiResponse.ok(null, "Task sters cu succes"));
    }
}
