package com.example.remediaStats.modules.taskuri.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.example.remediaStats.modules.taskuri.model.Task;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatus(String status);
    List<Task> findByPriority(String priority);
    List<Task> findByGestiuneId(Long gestiuneId);
    List<Task> findByAssignedTo(Long userId);
    List<Task> findByStatusAndGestiuneId(String status, Long gestiuneId);
}
