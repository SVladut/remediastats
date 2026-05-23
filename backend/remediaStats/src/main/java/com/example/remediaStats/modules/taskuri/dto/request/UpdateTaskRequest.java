package com.example.remediaStats.modules.taskuri.dto.request;

import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO pentru actualizarea unui task.
 */
public class UpdateTaskRequest {

    @Size(max = 255, message = "Titlul taskului nu trebuie sa depaseasca 255 caractere")
    private String title;

    @Size(max = 4000, message = "Descrierea nu trebuie sa depaseasca 4000 caractere")
    private String description;

    private TaskPriority priority;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    private Long assignedTo;

    private Long gestiuneId;

    private Long comandaNormalaId;

    private Long comandaSpecialaId;

    @Size(max = 4000, message = "Observatiile nu trebuie sa depaseasca 4000 caractere")
    private String observatii;

    private Long updatedBy;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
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

    public Long getComandaNormalaId() {
        return comandaNormalaId;
    }

    public void setComandaNormalaId(Long comandaNormalaId) {
        this.comandaNormalaId = comandaNormalaId;
    }

    public Long getComandaSpecialaId() {
        return comandaSpecialaId;
    }

    public void setComandaSpecialaId(Long comandaSpecialaId) {
        this.comandaSpecialaId = comandaSpecialaId;
    }

    public String getObservatii() {
        return observatii;
    }

    public void setObservatii(String observatii) {
        this.observatii = observatii;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
