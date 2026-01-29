package com.issatso.bibliobackend.controller;

import com.issatso.bibliobackend.dto.LoanRequestDTO;
import com.issatso.bibliobackend.dto.LoanResponseDTO;
import com.issatso.bibliobackend.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Gestion des Prêts", description = "APIs pour gérer les prêts de livres")
@SecurityRequirement(name = "bearerAuth")
public class LoanController {

    @Autowired
    private LoanService loanService;

    /**
     * Enregistrer un emprunt
     * Accès : LIBRARIAN (JWT requis)
     */
    @PostMapping("/checkout")
    @PreAuthorize("hasAnyRole('LIBRARIAN')")
    @Operation(summary = "Enregistrer un nouvel emprunt")
    public ResponseEntity<LoanResponseDTO> checkoutBook(
            @Valid @RequestBody LoanRequestDTO request) {
        LoanResponseDTO loan = loanService.checkoutBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);
    }

    /**
     * Enregistrer un retour
     * Accès : LIBRARIAN (JWT requis)
     */
    @PostMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('LIBRARIAN')")
    @Operation(summary = "Enregistrer le retour d'un livre")
    public ResponseEntity<LoanResponseDTO> returnBook(@PathVariable Long id) {
        LoanResponseDTO loan = loanService.returnBook(id);
        return ResponseEntity.ok(loan);
    }

    /**
     * Prolonger un prêt
     * Accès : MEMBER/LIBRARIAN (JWT requis)
     */
    @PatchMapping("/{id}/extend")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN')")
    @Operation(summary = "Prolonger un prêt de 14 jours")
    public ResponseEntity<LoanResponseDTO> extendLoan(@PathVariable Long id) {
        LoanResponseDTO loan = loanService.extendLoan(id);
        return ResponseEntity.ok(loan);
    }

    /**
     * Mes prêts en cours (MEMBER avec JWT)
     * Accès : MEMBER (JWT requis)
     */
    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('MEMBER')")
    @Operation(summary = "Récupérer mes prêts en cours")
    public ResponseEntity<List<LoanResponseDTO>> getMyLoans() {
        // Récupérer l'utilisateur connecté depuis le contexte de sécurité JWT
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        List<LoanResponseDTO> loans = loanService.getMyActiveLoans(username);
        return ResponseEntity.ok(loans);
    }

    /**
     * Tous les prêts actifs
     * Accès : LIBRARIAN (JWT requis)
     */
    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @Operation(summary = "Récupérer tous les prêts actifs")
    public ResponseEntity<List<LoanResponseDTO>> getAllActiveLoans() {
        List<LoanResponseDTO> loans = loanService.getAllActiveLoans();
        return ResponseEntity.ok(loans);
    }

    /**
     * Détails d'un prêt spécifique
     * Accès : MEMBER/LIBRARIAN (JWT requis)
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEMBER', 'LIBRARIAN')")
    @Operation(summary = "Récupérer les détails d'un prêt")
    public ResponseEntity<LoanResponseDTO> getLoanById(@PathVariable Long id) {
        LoanResponseDTO loan = loanService.getLoanById(id);
        return ResponseEntity.ok(loan);
    }

    @GetMapping("/search-by-barcode")
    @PreAuthorize("hasAnyRole('LIBRARIAN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Rechercher un prêt actif par code-barres")
    public ResponseEntity<LoanResponseDTO> searchLoanByBarcode(@RequestParam String barcode) {
        LoanResponseDTO loan = loanService.findActiveLoanByBarcode(barcode);
        return ResponseEntity.ok(loan);
    }
}