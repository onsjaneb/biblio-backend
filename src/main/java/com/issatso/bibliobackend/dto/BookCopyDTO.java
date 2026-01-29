package com.issatso.bibliobackend.dto;

import com.issatso.bibliobackend.enums.CopyStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookCopyDTO {

    private Long id;

    @NotBlank(message = "Le code-barres est obligatoire")
    @Size(min = 3, max = 50, message = "Le code-barres doit contenir entre 3 et 50 caractères")
    private String barcode;

    private CopyStatus status;

    @NotNull(message = "L'ID du livre est obligatoire")
    private Long bookId;

    // Pour l'affichage
    private String bookTitle;
    private String bookIsbn;
}