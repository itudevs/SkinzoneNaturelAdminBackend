package com.skinzoneadmin.skinzonenaturel.Dtos;

import java.util.Map;

public record DashBoardDto(
        Float totalSales,
        Float monthlySales,
        Float averageDailySales,
        Map.Entry<String ,Float> highestTreatmentCategory,
        Float profit
) {
}
