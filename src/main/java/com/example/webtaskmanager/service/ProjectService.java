package com.example.webtaskmanager.service;

import com.example.webtaskmanager.dto.ProjectDto;
import com.example.webtaskmanager.entity.Project;
import com.example.webtaskmanager.entity.User;
import java.util.stream.Collectors;
import com.example.webtaskmanager.exception.ResourceNotFoundException;
import com.example.webtaskmanager.repository.ProjectRepository;
import com.example.webtaskmanager.repository.UserRepository;
import com.example.webtaskmanager.security.UserPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    public ProjectService(ProjectRepository projectRepository, UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Project createProject(ProjectDto projectDto, UserPrincipal currentUser) {
        Project project = new Project();
        project.setName(projectDto.getName());
        project.setDescription(projectDto.getDescription());
        project.setStatus(projectDto.getStatus() != null ? projectDto.getStatus() : "PLANNED");
        project.setStartDate(projectDto.getStartDate() != null ? projectDto.getStartDate() : Instant.now());
        project.setEndDate(projectDto.getEndDate());
        
        // Initialisation manuelle des dates
        Instant now = Instant.now();
        project.setCreatedAt(now);
        project.setUpdatedAt(now);
        
        // Définir le propriétaire
        User owner = userRepository.findById(projectDto.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", projectDto.getOwnerId()));
        project.setOwnerId(owner.getId());
        
        // Ajouter les membres de l'équipe
        if (projectDto.getTeamMemberIds() != null && !projectDto.getTeamMemberIds().isEmpty()) {
            Set<User> teamMembers = new HashSet<>();
            for (Long memberId : projectDto.getTeamMemberIds()) {
                User member = userRepository.findById(memberId)
                        .orElseThrow(() -> new ResourceNotFoundException("User", "id", memberId));
                teamMembers.add(member);
            }
            project.setTeamMembers(teamMembers);
        }
        
        return projectRepository.save(project);
    }

    @Transactional
    public Project updateProject(Long id, ProjectDto projectDto, UserPrincipal currentUser) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        
        // Vérifier que l'utilisateur est le propriétaire
        if (!project.getOwnerId().equals(currentUser.getId())) {
            throw new SecurityException("You don't have permission to update this project");
        }
        
        boolean isModified = false;
        
        if (projectDto.getName() != null && !projectDto.getName().equals(project.getName())) {
            project.setName(projectDto.getName());
            isModified = true;
        }
        
        if (projectDto.getDescription() != null && !projectDto.getDescription().equals(project.getDescription())) {
            project.setDescription(projectDto.getDescription());
            isModified = true;
        }
        
        if (projectDto.getStatus() != null && !projectDto.getStatus().equals(project.getStatus())) {
            project.setStatus(projectDto.getStatus());
            isModified = true;
        }
        
        if (projectDto.getStartDate() != null && !projectDto.getStartDate().equals(project.getStartDate())) {
            project.setStartDate(projectDto.getStartDate());
            isModified = true;
        }
        
        if (projectDto.getEndDate() != null && !projectDto.getEndDate().equals(project.getEndDate())) {
            project.setEndDate(projectDto.getEndDate());
            isModified = true;
        }
        
        // Mettre à jour les membres de l'équipe si fournis
        if (projectDto.getTeamMemberIds() != null) {
            Set<Long> currentMemberIds = project.getTeamMembers().stream()
                    .map(User::getId)
                    .collect(Collectors.toSet());
            
            if (!currentMemberIds.equals(new HashSet<>(projectDto.getTeamMemberIds()))) {
                Set<User> teamMembers = new HashSet<>();
                for (Long memberId : projectDto.getTeamMemberIds()) {
                    User member = userRepository.findById(memberId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", memberId));
                    teamMembers.add(member);
                }
                project.setTeamMembers(teamMembers);
                isModified = true;
            }
        }
        
        if (isModified) {
            project.setUpdatedAt(Instant.now());
            return projectRepository.save(project);
        }
        
        return project;
    }

    @Transactional
    public void deleteProject(Long id, UserPrincipal currentUser) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
        
        // Vérifier que l'utilisateur est le propriétaire
        if (!project.getOwnerId().equals(currentUser.getId())) {
            throw new SecurityException("You don't have permission to delete this project");
        }
        
        projectRepository.delete(project);
    }
}
