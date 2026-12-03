package com.skinzoneadmin.skinzonenaturel.Dtos;

import com.skinzoneadmin.skinzonenaturel.structures.ExpenseCategory;

import java.time.LocalDate;

public record ExpenditureDto (
        Integer id,
        String name,
        Integer quantity,
        Float price,
        LocalDate date,
        ExpenseCategory category
){
}
