package com.example.webtaskmanager.service;

import com.example.webtaskmanager.entity.Task;
import com.example.webtaskmanager.model.TaskStatus;
import com.example.webtaskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Optional<Task> updateTaskStatus(Long taskId, TaskStatus newStatus) {
        return taskRepository.findById(taskId)
                .map(task -> {
                    task.setStatus(newStatus);
                    return taskRepository.save(task);
                });
    }
}
