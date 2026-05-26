package com.example.remediaStats.modules.taskuri.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Entitate pentru task-uri.
 */
@Entity
@Table(name = "taskuri")
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "titlu", nullable = false, length = 255)
    private String title;

    @Column(name = "descriere", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private TaskStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "prioritate", nullable = false, length = 30)
    private TaskPriority priority;

    @Column(name = "data_scadenta")
    private LocalDate dueDate;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "gestiune_id", nullable = false)
    private Long gestiuneId;

    @Column(name = "comanda_normala_id")
    private Long comandaNormalaId;

    @Column(name = "comanda_speciala_id")
    private Long comandaSpecialaId;

    @Column(name = "observatii", columnDefinition = "TEXT")
    private String observatii;

    @Column(name = "finalizat", nullable = false)
    private Boolean finalizat = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "updated_by")
    private Long updatedBy;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
        if (status == null) {
            status = TaskStatus.DE_FACUT;
        }
        syncFinalizatWithStatus();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = (LocalDateTime.now(ZoneId.of("Europe/Bucharest")));
        syncFinalizatWithStatus();
    }

    public void syncFinalizatWithStatus() {
        this.finalizat = TaskStatus.FINALIZAT.equals(status);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
        syncFinalizatWithStatus();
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

    public Boolean getFinalizat() {
        return finalizat;
    }

    public void setFinalizat(Boolean finalizat) {
        this.finalizat = finalizat;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }
}
