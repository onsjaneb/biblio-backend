package com.issatso.bibliobackend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 17)
    private String isbn;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 100)
    private String author;

    @Column(length = 100)
    private String publisher;

    @Column(length = 50)
    private String category;

    @Column(length = 1000)
    private String description;

    /**
     * Relation One-to-Many avec BookCopy
     * Un livre peut avoir plusieurs exemplaires physiques
     * cascade = ALL : toutes les opérations sur Book sont propagées aux BookCopy
     * orphanRemoval = true : si un BookCopy est retiré de la liste, il est supprimé de la BD
     */
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<BookCopy> copies = new ArrayList<>();
}