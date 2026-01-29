package com.issatso.bibliobackend.controller;

import com.issatso.bibliobackend.dto.SuspensionRequestDTO;
import com.issatso.bibliobackend.dto.UserDTO;
import com.issatso.bibliobackend.dto.UserRegistrationDTO;
import com.issatso.bibliobackend.enums.Role;
import com.issatso.bibliobackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Gestion des Utilisateurs", description = "APIs pour gérer les membres, bibliothécaires et administrateurs")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * Enregistrement d'un nouveau membre (Public)
     * Note: Utilisez plutôt /api/auth/register pour obtenir directement un token JWT
     */
    @PostMapping("/register")
    @Operation(summary = "Inscription d'un nouveau membre",
            description = "Permet à un utilisateur de créer un compte membre (utilisez /api/auth/register pour obtenir un JWT)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Compte créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "409", description = "L'utilisateur existe déjà")
    })
    public ResponseEntity<UserDTO> registerMember(@Valid @RequestBody UserRegistrationDTO dto) {
        UserDTO user = userService.registerMember(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * Créer un utilisateur avec un rôle spécifique (Admin uniquement avec JWT)
     */
    @PostMapping("/create")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Créer un utilisateur (Admin)",
            description = "Permet à un admin de créer un bibliothécaire ou un autre admin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
            @ApiResponse(responseCode = "403", description = "Accès refusé"),
            @ApiResponse(responseCode = "409", description = "L'utilisateur existe déjà")
    })
    public ResponseEntity<UserDTO> createUser(
            @Valid @RequestBody UserRegistrationDTO dto,
            @RequestParam Role role) {
        UserDTO user = userService.createUser(dto, role);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * Récupérer tous les utilisateurs (Admin/Librarian avec JWT)
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Liste de tous les utilisateurs",
            description = "Récupère la liste complète des utilisateurs")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    /**
     * Récupérer un utilisateur par ID (Admin/Librarian avec JWT)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Détails d'un utilisateur",
            description = "Récupère les informations d'un utilisateur spécifique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Récupérer un utilisateur par username (Admin/Librarian avec JWT)
     */
    @GetMapping("/username/{username}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Rechercher par nom d'utilisateur",
            description = "Récupère un utilisateur par son username")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        UserDTO user = userService.getUserByUsername(username);
        return ResponseEntity.ok(user);
    }

    /**
     * Suspendre un membre (Admin/Librarian avec JWT)
     */
    @PatchMapping("/{id}/suspend")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Suspendre un membre",
            description = "Bloque l'accès d'un membre suite à des retards ou abus")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Membre suspendu avec succès"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> suspendMember(
            @PathVariable Long id,
            @Valid @RequestBody SuspensionRequestDTO request) {
        UserDTO user = userService.suspendMember(id, request.getReason());
        return ResponseEntity.ok(user);
    }

    /**
     * Réactiver un membre (Admin/Librarian avec JWT)
     */
    @PatchMapping("/{id}/unsuspend")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Réactiver un membre",
            description = "Lève la suspension d'un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Membre réactivé avec succès"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> unsuspendMember(@PathVariable Long id) {
        UserDTO user = userService.unsuspendMember(id);
        return ResponseEntity.ok(user);
    }

    /**
     * Supprimer un utilisateur (Admin uniquement avec JWT)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Supprimer un utilisateur",
            description = "Supprime définitivement un utilisateur (Admin uniquement)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Utilisateur supprimé avec succès"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}