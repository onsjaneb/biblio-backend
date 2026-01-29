package com.issatso.bibliobackend.dto;

import com.issatso.bibliobackend.enums.LoanStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanResponseDTO {

    private Long id;

    // Informations sur le livre
    private String bookTitle;
    private String bookIsbn;

    // Informations sur l'exemplaire
    private String copyBarcode;

    // Informations sur le membre
    private String memberUsername;
    private String memberName; // firstName + lastName

    // Dates
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;

    // Statut
    private LoanStatus status;

    // Champ calculé
    private Boolean isOverdue;
}