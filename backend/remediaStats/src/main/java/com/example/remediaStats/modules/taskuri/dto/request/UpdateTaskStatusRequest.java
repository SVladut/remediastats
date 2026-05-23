package com.example.remediaStats.modules.taskuri.dto.request;

import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

/**
 * DTO pentru schimbarea statusului unui task.
 */
public class UpdateTaskStatusRequest {

    @NotNull(message = "Statusul taskului este obligatoriu")
    private TaskStatus status;

    private Long updatedBy;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
