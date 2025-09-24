package com.example.webtaskmanager.repository;

import com.example.webtaskmanager.entity.Project;
import com.example.webtaskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    
    // Trouver tous les projets où l'utilisateur est propriétaire ou membre de l'équipe
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN p.teamMembers tm " +
           "WHERE p.ownerId = :userId OR tm.id = :userId")
    List<Project> findByOwnerIdOrTeamMembersId(@Param("userId") Long userId);
    
    // Trouver un projet par ID avec chargement des membres de l'équipe
    @Query("SELECT DISTINCT p FROM Project p " +
           "LEFT JOIN FETCH p.teamMembers " +
           "WHERE p.id = :projectId")
    Optional<Project> findByIdWithTeamMembers(@Param("projectId") Long projectId);
    
    // Vérifier si un utilisateur est propriétaire d'un projet
    boolean existsByIdAndOwnerId(Long projectId, Long ownerId);
    
    // Vérifier si un utilisateur est membre d'un projet (propriétaire ou membre de l'équipe)
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM Project p LEFT JOIN p.teamMembers tm " +
           "WHERE p.id = :projectId AND (p.ownerId = :userId OR tm.id = :userId)")
    boolean isUserProjectMember(@Param("projectId") Long projectId, @Param("userId") Long userId);
    
    List<Project> findByOwnerId(Long ownerId);
}
