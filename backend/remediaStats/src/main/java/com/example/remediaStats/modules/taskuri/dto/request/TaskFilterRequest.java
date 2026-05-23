package com.example.remediaStats.modules.taskuri.dto.request;

import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;

/**
 * DTO pentru filtrarea task-urilor.
 */
public class TaskFilterRequest {

    private TaskStatus status;
    private TaskPriority priority;
    private Long assignedTo;
    private Long gestiuneId;
    private Boolean finalizat;
    private Boolean overdue;
    private String search;
    private String sortBy;
    private String sortOrder;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDateFrom;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDateTo;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public Long getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(Long assignedTo) {
        this.assignedTo = assignedTo;
    }

    public Long getGestiuneId() {
        return gestiuneId;
    }

    public void setGestiuneId(Long gestiuneId) {
        this.gestiuneId = gestiuneId;
    }

    public Boolean getFinalizat() {
        return finalizat;
    }

    public void setFinalizat(Boolean finalizat) {
        this.finalizat = finalizat;
    }

    public Boolean getOverdue() {
        return overdue;
    }

    public void setOverdue(Boolean overdue) {
        this.overdue = overdue;
    }

    public String getSearch() {
        return search;
    }

    public void setSearch(String search) {
        this.search = search;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public LocalDate getDueDateFrom() {
        return dueDateFrom;
    }

    public void setDueDateFrom(LocalDate dueDateFrom) {
        this.dueDateFrom = dueDateFrom;
    }

    public LocalDate getDueDateTo() {
        return dueDateTo;
    }

    public void setDueDateTo(LocalDate dueDateTo) {
        this.dueDateTo = dueDateTo;
    }
}
