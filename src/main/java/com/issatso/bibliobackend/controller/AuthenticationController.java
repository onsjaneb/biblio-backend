package com.issatso.bibliobackend.controller;

import com.issatso.bibliobackend.dto.AuthenticationRequest;
import com.issatso.bibliobackend.dto.AuthenticationResponse;
import com.issatso.bibliobackend.dto.UserRegistrationDTO;
import com.issatso.bibliobackend.security.JwtUtil;
import com.issatso.bibliobackend.service.CustomUserDetailsService;
import com.issatso.bibliobackend.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification JWT", description = "Endpoints pour l'authentification JWT")
public class AuthenticationController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private CustomUserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserService userService;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    /**
     * Login avec JWT
     */
    @PostMapping("/login")
    @Operation(summary = "Se connecter et obtenir un token JWT")
    public ResponseEntity<?> login(@Valid @RequestBody AuthenticationRequest request) {
        try {
            // Authentifier l'utilisateur
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Nom d'utilisateur ou mot de passe incorrect");
        }

        // Charger les détails de l'utilisateur
        final UserDetails userDetails = userDetailsService.loadUserByUsername(request.getUsername());

        // Générer le token JWT
        final String jwt = jwtUtil.generateToken(userDetails);

        // Récupérer le rôle
        String role = userDetails.getAuthorities().stream()
                .findFirst()
                .map(auth -> auth.getAuthority())
                .orElse("ROLE_MEMBER");

        // Créer la réponse
        AuthenticationResponse response = new AuthenticationResponse(
                jwt,
                userDetails.getUsername(),
                role,
                jwtExpiration
        );

        return ResponseEntity.ok(response);
    }

    /**
     * Register (inscription) - retourne directement un token JWT
     */
    @PostMapping("/register")
    @Operation(summary = "S'inscrire et obtenir un token JWT")
    public ResponseEntity<?> register(@Valid @RequestBody UserRegistrationDTO dto) {
        try {
            // Créer l'utilisateur
            userService.registerMember(dto);

            // Authentifier automatiquement après l'inscription
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            dto.getUsername(),
                            dto.getPassword()
                    )
            );

            // Charger les détails
            final UserDetails userDetails = userDetailsService.loadUserByUsername(dto.getUsername());

            // Générer le token
            final String jwt = jwtUtil.generateToken(userDetails);

            // Récupérer le rôle
            String role = userDetails.getAuthorities().stream()
                    .findFirst()
                    .map(auth -> auth.getAuthority())
                    .orElse("ROLE_MEMBER");

            // Créer la réponse
            AuthenticationResponse response = new AuthenticationResponse(
                    jwt,
                    userDetails.getUsername(),
                    role,
                    jwtExpiration
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Erreur lors de l'inscription : " + e.getMessage());
        }
    }

    /**
     * Vérifier si le token est valide
     */
    @GetMapping("/validate")
    @Operation(summary = "Valider un token JWT")
    public ResponseEntity<?> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7); // Enlever "Bearer "
            String username = jwtUtil.extractUsername(token);
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtil.validateToken(token, userDetails)) {
                return ResponseEntity.ok("Token valide");
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token invalide");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token invalide");
        }
    }
}