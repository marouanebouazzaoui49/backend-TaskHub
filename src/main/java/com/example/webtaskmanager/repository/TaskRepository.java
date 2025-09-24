package com.example.webtaskmanager.repository;

import com.example.webtaskmanager.entity.Task;
import com.example.webtaskmanager.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssigneeId(Long assigneeId);
    List<Task> findByVitalTrue();

    // Trouver toutes les tâches d'un projet
    @Query("SELECT t FROM Task t WHERE t.projectId = :projectId")
    List<Task> findByProjectId(@Param("projectId") Long projectId);
    
    // Trouver les tâches par statut
    List<Task> findByStatus(TaskStatus status);
    
    // Trouver les tâches par projet et statut
    @Query("SELECT t FROM Task t WHERE t.projectId = :projectId AND t.status = :status")
    List<Task> findByProjectIdAndStatus(@Param("projectId") Long projectId, @Param("status") TaskStatus status);
}
