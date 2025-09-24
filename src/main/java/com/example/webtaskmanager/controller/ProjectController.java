package com.example.webtaskmanager.controller;

import com.example.webtaskmanager.entity.Project;
import com.example.webtaskmanager.entity.Task;
import com.example.webtaskmanager.repository.ProjectRepository;
import com.example.webtaskmanager.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProjectController {
    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;

    @GetMapping("/projects")
    public ResponseEntity<List<Project>> getAllProjects() {
        return ResponseEntity.ok(projectRepository.findAll());
    }

    @PostMapping("/projects")
    public ResponseEntity<?> createProject(@RequestBody Project project) {
        if (project.getName() == null || project.getName().isEmpty()) {
            return ResponseEntity.badRequest().body("Le nom du projet est obligatoire");
        }
        if (project.getStartDate() == null) {
            return ResponseEntity.badRequest().body("La date de début est obligatoire");
        }

        // Ajouter createdAt et updatedAt automatiquement
        project.setCreatedAt(Instant.now());
        project.setUpdatedAt(Instant.now());

        return ResponseEntity.ok(projectRepository.save(project));
    }

    @PutMapping("/projects/{id}")
    public ResponseEntity<?> updateProject(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        return projectRepository.findById(id)
                .map(project -> {
                    // Mise à jour des champs de base
                    if (updates.containsKey("name")) {
                        String name = (String) updates.get("name");
                        if (name != null && !name.trim().isEmpty()) {
                            project.setName(name);
                        }
                    }

                    if (updates.containsKey("description")) {
                        project.setDescription((String) updates.get("description"));
                    }

                    // Gestion des dates envoyées en ISO 8601
                    if (updates.containsKey("startDate") && updates.get("startDate") != null) {
                        project.setStartDate(Instant.parse((String) updates.get("startDate")));
                    }

                    if (updates.containsKey("endDate") && updates.get("endDate") != null) {
                        project.setEndDate(Instant.parse((String) updates.get("endDate")));
                    }

                    if (updates.containsKey("status")) {
                        String status = (String) updates.get("status");
                        if (status != null && !status.trim().isEmpty()) {
                            project.setStatus(status);
                        }
                    }

                    if (updates.containsKey("ownerId") && updates.get("ownerId") != null) {
                        project.setOwnerId(Long.valueOf(updates.get("ownerId").toString()));
                    }

                    // Mise à jour automatique de updatedAt
                    project.setUpdatedAt(Instant.now());

                    Project updatedProject = projectRepository.save(project);
                    return ResponseEntity.ok(updatedProject);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/projects/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable Long id) {
        return projectRepository.findById(id)
                .map(project -> {
                    projectRepository.delete(project);
                    return ResponseEntity.ok().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/projects/{projectId}/tasks")
    public ResponseEntity<List<Task>> getTasksByProject(@PathVariable Long projectId) {
        List<Task> tasks = taskRepository.findByProjectId(projectId);
        return ResponseEntity.ok(tasks);
    }


}
