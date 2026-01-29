package com.issatso.bibliobackend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsDTO {

    private Long totalBooks;
    private Long totalCopies;
    private Long availableCopies;
    private Long totalMembers;
    private Long activeLoans;
    private Long overdueLoans;
    private Long suspendedMembers;
}