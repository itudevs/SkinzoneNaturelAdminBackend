package com.skinzoneadmin.skinzonenaturel.Dtos;

import com.skinzoneadmin.skinzonenaturel.structures.ExpenseCategory;

import java.time.LocalDate;

public record AddExpenditureDto(
        String name,
        Integer quantity,
        Float price,
        LocalDate date,
        ExpenseCategory category
) {
}
