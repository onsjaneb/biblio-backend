package com.issatso.bibliobackend.service;

import com.issatso.bibliobackend.dto.UserDTO;
import com.issatso.bibliobackend.dto.UserRegistrationDTO;
import com.issatso.bibliobackend.entity.User;
import com.issatso.bibliobackend.enums.Role;
import com.issatso.bibliobackend.exception.ResourceNotFoundException;
import com.issatso.bibliobackend.exception.UserAlreadyExistsException;
import com.issatso.bibliobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Enregistrer un nouveau membre (inscription publique)
     */
    public UserDTO registerMember(UserRegistrationDTO dto) {
        // Vérifier si l'username existe déjà
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UserAlreadyExistsException("Ce nom d'utilisateur existe déjà : " + dto.getUsername());
        }

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new UserAlreadyExistsException("Cet email est déjà utilisé : " + dto.getEmail());
        }

        // Créer le nouvel utilisateur
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setRole(Role.MEMBER); // Par défaut : MEMBER
        user.setSuspended(false);

        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    /**
     * Créer un utilisateur avec un rôle spécifique (Admin uniquement)
     */
    public UserDTO createUser(UserRegistrationDTO dto, Role role) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new UserAlreadyExistsException("Ce nom d'utilisateur existe déjà : " + dto.getUsername());
        }

        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new UserAlreadyExistsException("Cet email est déjà utilisé : " + dto.getEmail());
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setRole(role);
        user.setSuspended(false);

        User savedUser = userRepository.save(user);
        return mapToDTO(savedUser);
    }

    /**
     * Récupérer tous les utilisateurs
     */
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer tous les membres (pour le formulaire de prêt)
     */
    public List<UserDTO> getAllMembers() {
        return userRepository.findByRole(Role.MEMBER)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer un utilisateur par ID
     */
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + id));
        return mapToDTO(user);
    }

    /**
     * Récupérer un utilisateur par username
     */
    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + username));
        return mapToDTO(user);
    }

    /**
     * Suspendre un membre
     */
    public UserDTO suspendMember(Long userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));

        user.setSuspended(true);
        user.setSuspensionReason(reason);

        User updated = userRepository.save(user);
        return mapToDTO(updated);
    }

    /**
     * Réactiver un membre
     */
    public UserDTO unsuspendMember(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));

        user.setSuspended(false);
        user.setSuspensionReason(null);

        User updated = userRepository.save(user);
        return mapToDTO(updated);
    }

    /**
     * Supprimer un utilisateur
     */
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));
        userRepository.delete(user);
    }

    /**
     * Statistiques : Nombre total de membres
     */
    public long getTotalMembers() {
        return userRepository.findByRole(Role.MEMBER).size();
    }

    /**
     * Mapper User → UserDTO
     */
    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setRole(user.getRole());
        dto.setSuspended(user.isSuspended());
        dto.setSuspensionReason(user.getSuspensionReason());
        return dto;
    }
}