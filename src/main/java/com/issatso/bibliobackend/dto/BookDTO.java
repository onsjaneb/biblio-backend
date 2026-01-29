package com.issatso.bibliobackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookDTO {

    private Long id;

    @NotBlank(message = "L'ISBN est obligatoire")
    @Pattern(regexp = "^978-\\d{10}$", message = "Format ISBN invalide (ex: 978-0132350884)")
    private String isbn;

    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 1, max = 255, message = "Le titre doit contenir entre 1 et 255 caractères")
    private String title;

    @Size(max = 100, message = "Le nom de l'auteur ne peut pas dépasser 100 caractères")
    private String author;

    @Size(max = 100, message = "Le nom de l'éditeur ne peut pas dépasser 100 caractères")
    private String publisher;

    @Size(max = 50, message = "La catégorie ne peut pas dépasser 50 caractères")
    private String category;

    @Size(max = 1000, message = "La description ne peut pas dépasser 1000 caractères")
    private String description;

    // Champs calculés (non stockés en base)
    private Integer totalCopies;
    private Integer availableCopies;
}