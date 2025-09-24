package com.example.webtaskmanager.entity;

import com.example.webtaskmanager.model.TaskPriority;
import com.example.webtaskmanager.model.TaskStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    private String description;

    @NotNull(message = "L'ID du projet est obligatoire")
    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "assignee_id")
    private Long assigneeId;

    @NotNull(message = "L'ID du créateur est obligatoire")
    @Column(name = "reporter_id", nullable = false)
    private Long reporterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskStatus status = TaskStatus.TODO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TaskPriority priority = TaskPriority.MEDIUM;

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean vital = false;

    @Column(name = "due_date")
    private Instant dueDate;

    @Column(name = "created_at", updatable = false, nullable = false)
    @CreationTimestamp
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = Instant.now();
        }
        if (this.status == null) {
            this.status = TaskStatus.TODO;
        }
        if (this.priority == null) {
            this.priority = TaskPriority.MEDIUM;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // ====================================
    // Méthodes utilitaires
    // ====================================
    
    /**
     * Vérifie si la tâche est terminée
     */
    public boolean isCompleted() {
        return TaskStatus.DONE.equals(status);
    }

    /**
     * Vérifie si la tâche est bloquée
     */
    public boolean isBlocked() {
        return TaskStatus.BLOCKED.equals(status);
    }

    /**
     * Vérifie si la tâche est en cours
     */
    public boolean isInProgress() {
        return TaskStatus.IN_PROGRESS.equals(status);
    }

    /**
     * Vérifie si la tâche est en retard
     */
    public boolean isOverdue() {
        return dueDate != null && Instant.now().isAfter(dueDate) && !isCompleted();
    }

    /**
     * Vérifie si la tâche est de haute priorité
     */
    public boolean isHighPriority() {
        return priority == TaskPriority.HIGH || priority == TaskPriority.CRITICAL;
    }

    /**
     * Vérifie si l'utilisateur est le créateur de la tâche
     */
    public boolean isReporter(Long userId) {
        return userId != null && userId.equals(reporterId);
    }

    /**
     * Vérifie si l'utilisateur est assigné à la tâche
     */
    public boolean isAssignee(Long userId) {
        return userId != null && userId.equals(assigneeId);
    }

    /**
     * Met à jour les champs modifiables de la tâche
     */
    public void updateFrom(Task source) {
        if (source == null) return;
        
        if (source.getTitle() != null) {
            this.title = source.getTitle();
        }
        if (source.getDescription() != null) {
            this.description = source.getDescription();
        }
        if (source.getStatus() != null) {
            this.status = source.getStatus();
        }
        if (source.getPriority() != null) {
            this.priority = source.getPriority();
        }
        if (source.getDueDate() != null) {
            this.dueDate = source.getDueDate();
        }
        if (source.getAssigneeId() != null) {
            this.assigneeId = source.getAssigneeId();
        }
    }
}
