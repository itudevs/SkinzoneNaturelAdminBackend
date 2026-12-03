package com.skinzoneadmin.skinzonenaturel.Dtos;

public record DashBoardDto(
        Float totalSales,
        Float monthlySales,
        Float averageDailySales,
        String highestTreatmentCategory,
        Float profit
) {
}
