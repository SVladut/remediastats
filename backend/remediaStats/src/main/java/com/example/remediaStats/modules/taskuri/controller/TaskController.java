package com.example.remediaStats.modules.taskuri.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.extern.slf4j.Slf4j;
import com.example.remediaStats.modules.taskuri.dto.CreateTaskRequest;
import com.example.remediaStats.modules.taskuri.dto.TaskResponse;
import com.example.remediaStats.modules.taskuri.service.TaskService;
import com.example.remediaStats.common.response.ApiResponse;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/taskuri")
@CrossOrigin(origins = "*")
@Slf4j
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskResponse>> create(@RequestBody CreateTaskRequest request) {
        log.info("POST /api/taskuri - Creating new task");
        TaskResponse response = taskService.create(request);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(ApiResponse.created(response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getAll() {
        log.info("GET /api/taskuri - Fetching all tasks");
        List<TaskResponse> response = taskService.getAll();
        return ResponseEntity.ok(ApiResponse.ok(response, "Taskuri încărcate cu succes"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        log.info("GET /api/taskuri/{} - Fetching task", id);
        TaskResponse response = taskService.getById(id);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByStatus(@PathVariable String status) {
        log.info("GET /api/taskuri/status/{} - Fetching tasks by status", status);
        List<TaskResponse> response = taskService.getByStatus(status);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @GetMapping("/gestiune/{gestiuneId}")
    public ResponseEntity<ApiResponse<List<TaskResponse>>> getByGestiune(@PathVariable Long gestiuneId) {
        log.info("GET /api/taskuri/gestiune/{} - Fetching tasks by gestiune", gestiuneId);
        List<TaskResponse> response = taskService.getByGestiune(gestiuneId);
        return ResponseEntity.ok(ApiResponse.ok(response));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskResponse>> update(
            @PathVariable Long id,
            @RequestBody CreateTaskRequest request) {
        log.info("PATCH /api/taskuri/{} - Updating task", id);
        TaskResponse response = taskService.update(id, request);
        return ResponseEntity.ok(ApiResponse.ok(response, "Task actualizat cu succes"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        log.info("PUT /api/taskuri/{}/status - Updating task status", id);
        String newStatus = request.get("status");
        TaskResponse response = taskService.updateStatus(id, newStatus);
        return ResponseEntity.ok(ApiResponse.ok(response, "Status task actualizat"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        log.info("DELETE /api/taskuri/{} - Deleting task", id);
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

