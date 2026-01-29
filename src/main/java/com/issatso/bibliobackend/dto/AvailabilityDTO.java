package com.issatso.bibliobackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityDTO {

    private Long bookId;
    private String bookTitle;
    private Long totalCopies;
    private Long availableCopies;
    private boolean isAvailable;

    public AvailabilityDTO(Long bookId, String bookTitle, Long totalCopies, Long availableCopies) {
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.isAvailable = availableCopies > 0;
    }
}