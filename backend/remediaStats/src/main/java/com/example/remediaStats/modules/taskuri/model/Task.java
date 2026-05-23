package com.example.remediaStats.modules.taskuri.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "task")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "status", nullable = false, length = 30)
    private String status; // DE_FACUT, IN_LUCRU, BLOCAT, FINALIZAT, ANULAT

    @Column(name = "priority", nullable = false, length = 30)
    private String priority; // SCAZUTA, MEDIE, RIDICATA, CRITICA

    @Column(name = "due_date")
    private LocalDateTime dueDate;

    @Column(name = "assigned_to")
    private Long assignedTo;

    @Column(name = "gestiune_id")
    private Long gestiuneId;

    @Column(name = "comanda_normala_id")
    private Long comandaNormalaId;

    @Column(name = "comanda_speciala_id")
    private Long comenzaSpecialaId;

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
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "DE_FACUT";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
