package com.example.webtaskmanager.dto;

import com.example.webtaskmanager.model.TaskPriority;
import com.example.webtaskmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class TaskRequest {
    @NotBlank(message = "Le titre est obligatoire")
    @Size(max = 200, message = "Le titre ne doit pas dépasser 200 caractères")
    private String title;

    @Size(max = 2000, message = "La description ne doit pas dépasser 2000 caractères")
    private String description;

    @NotNull(message = "L'ID du projet est obligatoire")
    private Long projectId;

    private Long assigneeId;

    private TaskStatus status;

    private TaskPriority priority;

    private boolean vital = false;

    private Instant dueDate;
}
