package com.example.webtaskmanager.dto;

import com.example.webtaskmanager.model.TaskPriority;
import com.example.webtaskmanager.model.TaskStatus;
import lombok.Data;

import java.time.Instant;

@Data
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private Long projectId;
    private Long assigneeId;
    private Long reporterId;
    private TaskStatus status;
    private TaskPriority priority;
    private boolean vital;
    private Instant dueDate;
    private Instant createdAt;
    private Instant updatedAt;
}
