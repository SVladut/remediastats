package com.example.remediaStats.modules.taskuri.dto.request;

import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * DTO pentru crearea unui task.
 */
public class CreateTaskRequest {

    @NotBlank(message = "Titlul taskului este obligatoriu")
    @Size(max = 255, message = "Titlul taskului nu trebuie sa depaseasca 255 caractere")
    private String title;

    @Size(max = 4000, message = "Descrierea nu trebuie sa depaseasca 4000 caractere")
    private String description;

    private TaskStatus status;

    @NotNull(message = "Prioritatea este obligatorie")
    private TaskPriority priority;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dueDate;

    private Long assignedTo;

    @NotNull(message = "ID-ul gestiunii este obligatoriu")
    private Long gestiuneId;

    private Long comandaNormalaId;

    private Long comandaSpecialaId;

    @Size(max = 4000, message = "Observatiile nu trebuie sa depaseasca 4000 caractere")
    private String observatii;

    private Long createdBy;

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

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }
}
