package com.example.webtaskmanager.service;

import com.example.webtaskmanager.dto.UserProfileDto;
import com.example.webtaskmanager.dto.UserRequestDto;
import com.example.webtaskmanager.dto.UserResponseDto;
import com.example.webtaskmanager.entity.User;
import com.example.webtaskmanager.exception.ResourceAlreadyExistsException;
import com.example.webtaskmanager.exception.ResourceNotFoundException;
import com.example.webtaskmanager.repository.UserRepository;
import com.example.webtaskmanager.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponseDto createUser(UserRequestDto userRequest) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(userRequest.getEmail())) {
            throw new ResourceAlreadyExistsException("Email", userRequest.getEmail());
        }

        // Vérifier si le nom d'utilisateur existe déjà
        if (userRepository.existsByUsername(userRequest.getUsername())) {
            throw new ResourceAlreadyExistsException("Username", userRequest.getUsername());
        }

        // Créer un nouvel utilisateur
        User user = new User();
        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        user.setFullName(userRequest.getFullName());
        user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
        user.setRole(userRequest.getRole());

        User savedUser = userRepository.save(user);
        return convertToResponseDto(savedUser);
    }

    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::convertToResponseDto)
                .collect(Collectors.toList());
    }

    public Optional<UserResponseDto> getUserById(Long id) {
        return userRepository.findById(id)
                .map(this::convertToResponseDto);
    }

    @Transactional
    public Optional<UserResponseDto> updateUser(Long id, UserRequestDto userRequest) {
        return userRepository.findById(id).map(user -> {
            // Mettre à jour les champs de l'utilisateur
            if (userRequest.getUsername() != null && !userRequest.getUsername().equals(user.getUsername())) {
                if (userRepository.existsByUsername(userRequest.getUsername())) {
                    throw new IllegalArgumentException("Username already in use");
                }
                user.setUsername(userRequest.getUsername());
            }
            
            if (userRequest.getEmail() != null && !userRequest.getEmail().equals(user.getEmail())) {
                if (userRepository.existsByEmail(userRequest.getEmail())) {
                    throw new IllegalArgumentException("Email already in use");
                }
                user.setEmail(userRequest.getEmail());
            }
            
            if (userRequest.getFullName() != null) {
                user.setFullName(userRequest.getFullName());
            }
            
            if (userRequest.getPassword() != null && !userRequest.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(userRequest.getPassword()));
            }
            
            if (userRequest.getRole() != null) {
                user.setRole(userRequest.getRole());
            }
            
            User updatedUser = userRepository.save(user);
            return convertToResponseDto(updatedUser);
        });
    }
    
    @Transactional
    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        }
        return false;
    }
    
    // Méthodes existantes conservées pour la rétrocompatibilité
    public UserProfileDto getCurrentUser(UserPrincipal currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", currentUser.getId()));
        return convertToProfileDto(user);
    }
    
    @Transactional
    public UserResponseDto updateUserRole(Long userId, String role, Long currentUserId) {
        if (userId.equals(currentUserId)) {
            throw new IllegalArgumentException("Vous ne pouvez pas modifier votre propre rôle");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                
        if (!List.of("ROLE_ADMIN", "ROLE_MANAGER", "ROLE_USER").contains(role)) {
            throw new IllegalArgumentException("Rôle invalide. Les rôles valides sont : ROLE_ADMIN, ROLE_MANAGER, ROLE_USER");
        }

        user.setRole(role);
        User updatedUser = userRepository.save(user);
        return convertToResponseDto(updatedUser);
    }
    
    private UserResponseDto convertToResponseDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }
    
    private UserProfileDto convertToProfileDto(User user) {
        UserProfileDto dto = new UserProfileDto();
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        return dto;
    }
}
