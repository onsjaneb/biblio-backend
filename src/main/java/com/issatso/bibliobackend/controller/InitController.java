package com.issatso.bibliobackend.controller;

import com.issatso.bibliobackend.dto.UserDTO;
import com.issatso.bibliobackend.dto.UserRegistrationDTO;
import com.issatso.bibliobackend.enums.Role;
import com.issatso.bibliobackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/init")
@Tag(name = "Initialisation", description = "Endpoints pour initialiser le système (À DÉSACTIVER EN PRODUCTION)")
public class InitController {

    @Autowired
    private UserService userService;

    @Value("${app.init.enabled:true}")
    private boolean initEnabled;

    /**
     * Créer le premier admin (À utiliser UNE SEULE FOIS)
     */
    @PostMapping("/admin")
    @Operation(summary = "Créer le premier administrateur",
            description = "Endpoint temporaire pour créer le premier admin. À désactiver après utilisation.")
    public ResponseEntity<?> createFirstAdmin(@Valid @RequestBody UserRegistrationDTO dto) {
        if (!initEnabled) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Endpoint d'initialisation désactivé");
        }

        try {
            UserDTO user = userService.createUser(dto, Role.ADMIN);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur : " + e.getMessage());
        }
    }

    /**
     * Créer le premier librarian
     */
    @PostMapping("/librarian")
    @Operation(summary = "Créer le premier bibliothécaire",
            description = "Endpoint temporaire pour créer le premier librarian. À désactiver après utilisation.")
    public ResponseEntity<?> createFirstLibrarian(@Valid @RequestBody UserRegistrationDTO dto) {
        if (!initEnabled) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Endpoint d'initialisation désactivé");
        }

        try {
            UserDTO user = userService.createUser(dto, Role.LIBRARIAN);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur : " + e.getMessage());
        }
    }

    /**
     * Vérifier le statut de l'initialisation
     */
    @GetMapping("/status")
    @Operation(summary = "Vérifier si l'initialisation est active")
    public ResponseEntity<Map<String, Object>> getInitStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("initEnabled", initEnabled);
        status.put("message", initEnabled ?
                "L'initialisation est active" :
                "L'initialisation est désactivée");
        return ResponseEntity.ok(status);
    }
}