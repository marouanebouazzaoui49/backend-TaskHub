package com.example.webtaskmanager.controller;

import com.example.webtaskmanager.dto.TaskRequest;
import com.example.webtaskmanager.dto.TaskResponse;
import com.example.webtaskmanager.dto.UpdateTaskStatusRequest;
import com.example.webtaskmanager.entity.Task;
import com.example.webtaskmanager.model.TaskStatus;
import com.example.webtaskmanager.repository.TaskRepository;
import com.example.webtaskmanager.mapper.TaskMapper;
import com.example.webtaskmanager.security.CurrentUser;
import com.example.webtaskmanager.security.UserPrincipal;
import com.example.webtaskmanager.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.repository.query.Param;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:4200") // Autorise Angular seulement sur se port
@RequiredArgsConstructor

public class TaskController {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final TaskService taskService;


    // Récupérer toutes les tâches de l'utilisateur connecté
    @GetMapping("/user")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<List<TaskResponse>> getTasksOfCurrentUser(@CurrentUser UserPrincipal currentUser) {
        List<TaskResponse> tasks = taskRepository.findAll().stream()
                .filter(task -> task.getReporterId().equals(currentUser.getId()))
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tasks);
    }


    // Créer une tâche
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<TaskResponse> createTask(
            @Valid @RequestBody TaskRequest request,
            @CurrentUser UserPrincipal currentUser) {
        
        Task task = taskMapper.toEntity(request);
        task.setReporterId(currentUser.getId());
        Task savedTask = taskRepository.save(task);
        return ResponseEntity.ok(taskMapper.toDto(savedTask));
    }
    @GetMapping("/vital")
    public ResponseEntity<List<Task>> getVitalTasks() {
        List<Task> vitalTasks = taskRepository.findByVitalTrue();
        return ResponseEntity.ok(vitalTasks);
    }

    // Récupérer toutes les tâches
    @GetMapping
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll().stream()
                .map(taskMapper::toDto)
                .toList();
    }
    
    // Récupérer toutes les tâches d'un projet
    @GetMapping("/project/{projectId}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<List<TaskResponse>> getTasksByProject(@PathVariable Long projectId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        if (tasks.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        List<TaskResponse> response = tasks.stream()
                .map(taskMapper::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    // Récupérer une tâche par ID
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(task -> ResponseEntity.ok(taskMapper.toDto(task)))
                .orElse(ResponseEntity.notFound().build());
    }

    // Mettre à jour une tâche
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request) {

        return taskRepository.findById(id)
                .map(existingTask -> {
                    taskMapper.updateEntityFromDto(request, existingTask);
                    Task updatedTask = taskRepository.save(existingTask);
                    return ResponseEntity.ok(taskMapper.toDto(updatedTask));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // Supprimer une tâche
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER','MANAGER','ADMIN')")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(task -> {
                    taskRepository.delete(task);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
//
    // Récupérer les tâches par statut
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ROLE_USER')")
    public ResponseEntity<Task> updateTaskStatus(
            @PathVariable Long id,
            @RequestBody UpdateTaskStatusRequest statusRequest) {

        return taskService.updateTaskStatus(id, statusRequest.getStatus())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
