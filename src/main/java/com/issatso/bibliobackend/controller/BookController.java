package com.issatso.bibliobackend.controller;

import com.issatso.bibliobackend.dto.BookCopyDTO;
import com.issatso.bibliobackend.dto.BookDTO;
import com.issatso.bibliobackend.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
@Tag(name = "Gestion des Livres", description = "APIs pour gérer le catalogue de livres")
public class BookController {

    @Autowired
    private BookService bookService;

    /**
     * Liste des livres avec recherche et pagination
     * Accès : PUBLIC
     */
    @GetMapping
    @Operation(summary = "Rechercher des livres", description = "Liste tous les livres avec pagination et filtres")
    public ResponseEntity<Page<BookDTO>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BookDTO> books = bookService.searchBooks(title, author, category, pageable);
        return ResponseEntity.ok(books);
    }

    /**
     * Détails d'un livre
     * Accès : PUBLIC
     */
    @GetMapping("/{id}")
    @Operation(summary = "Détails d'un livre")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) {
        BookDTO book = bookService.getBookById(id);
        return ResponseEntity.ok(book);
    }

    /**
     * Vérifier la disponibilité
     * Accès : PUBLIC
     */
    @GetMapping("/{id}/availability")
    @Operation(summary = "Vérifier la disponibilité d'un livre")
    public ResponseEntity<Map<String, Object>> getAvailability(@PathVariable Long id) {
        Map<String, Object> availability = bookService.getAvailability(id);
        return ResponseEntity.ok(availability);
    }

    /**
     * Créer un livre
     * Accès : ADMIN (JWT requis)
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Créer un nouveau livre", description = "Ajouter un livre au catalogue")
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody BookDTO dto) {
        BookDTO created = bookService.createBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * Mettre à jour un livre
     * Accès : ADMIN (JWT requis)
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Mettre à jour un livre")
    public ResponseEntity<BookDTO> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookDTO dto) {
        dto.setId(id);
        BookDTO updated = bookService.updateBook(dto);
        return ResponseEntity.ok(updated);
    }

    /**
     * Ajouter un exemplaire
     * Accès : ADMIN (JWT requis)
     */
    @PostMapping("/{id}/copies")
    @PreAuthorize("hasAnyRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Ajouter un exemplaire", description = "Ajouter un exemplaire physique à un livre")
    public ResponseEntity<Void> addCopy(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String barcode = body.get("barcode");
        bookService.addCopy(id, barcode);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    /**
     * Récupérer toutes les copies d'un livre
     * Accès : LIBRARIAN, ADMIN
     */
    @GetMapping("/{id}/copies")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Récupérer toutes les copies d'un livre")
    public ResponseEntity<List<BookCopyDTO>> getBookCopies(@PathVariable Long id) {
        List<BookCopyDTO> copies = bookService.getCopiesByBookId(id);
        return ResponseEntity.ok(copies);
    }

    /**
     * Récupérer les copies disponibles d'un livre
     * Accès : LIBRARIAN, ADMIN
     */
    @GetMapping("/{id}/copies/available")
    @PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Récupérer les copies disponibles d'un livre")
    public ResponseEntity<List<BookCopyDTO>> getAvailableCopies(@PathVariable Long id) {
        List<BookCopyDTO> copies = bookService.getAvailableCopiesByBookId(id);
        return ResponseEntity.ok(copies);
    }

    /**
     * Supprimer un livre
     * Accès : ADMIN (JWT requis)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Supprimer un livre")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}