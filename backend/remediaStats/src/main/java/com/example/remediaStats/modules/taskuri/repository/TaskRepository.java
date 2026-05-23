package com.example.remediaStats.modules.taskuri.repository;

import com.example.remediaStats.modules.taskuri.model.Task;
import com.example.remediaStats.modules.taskuri.model.TaskPriority;
import com.example.remediaStats.modules.taskuri.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository pentru task-uri.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
            SELECT t FROM Task t
            WHERE (:status IS NULL OR t.status = :status)
              AND (:priority IS NULL OR t.priority = :priority)
              AND (:assignedTo IS NULL OR t.assignedTo = :assignedTo)
              AND (:gestiuneId IS NULL OR t.gestiuneId = :gestiuneId)
              AND (:finalizat IS NULL OR t.finalizat = :finalizat)
              AND (:dueDateFrom IS NULL OR t.dueDate >= :dueDateFrom)
              AND (:dueDateTo IS NULL OR t.dueDate <= :dueDateTo)
              AND (:search IS NULL OR :search = '' OR
                   LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(t.description, '')) LIKE LOWER(CONCAT('%', :search, '%')) OR
                   LOWER(COALESCE(t.observatii, '')) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:overdue = FALSE OR (t.finalizat = FALSE AND t.dueDate IS NOT NULL AND t.dueDate < :today))
            """)
    List<Task> search(
            @Param("status") TaskStatus status,
            @Param("priority") TaskPriority priority,
            @Param("assignedTo") Long assignedTo,
            @Param("gestiuneId") Long gestiuneId,
            @Param("finalizat") Boolean finalizat,
            @Param("dueDateFrom") LocalDate dueDateFrom,
            @Param("dueDateTo") LocalDate dueDateTo,
            @Param("search") String search,
            @Param("overdue") boolean overdue,
            @Param("today") LocalDate today
    );

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByPriority(TaskPriority priority);

    List<Task> findByAssignedTo(Long assignedTo);

    List<Task> findByGestiuneId(Long gestiuneId);

    List<Task> findByFinalizatFalse();

    List<Task> findByFinalizatFalseAndDueDateBefore(LocalDate dueDate);
}
