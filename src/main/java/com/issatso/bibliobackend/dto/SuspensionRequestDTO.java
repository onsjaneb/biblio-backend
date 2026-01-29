package com.issatso.bibliobackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SuspensionRequestDTO {
    @NotBlank(message = "La raison de la suspension est obligatoire")
    @Size(min = 10, max = 500, message = "La raison doit contenir entre 10 et 500 caractères")
    private String reason;
}