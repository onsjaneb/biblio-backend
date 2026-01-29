package com.issatso.bibliobackend.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequestDTO {
    @NotNull(message = "L'ID de l'exemplaire est obligatoire")
    private Long bookCopyId;

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private Long userId;
}