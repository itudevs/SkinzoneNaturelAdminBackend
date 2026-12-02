package com.skinzoneadmin.skinzonenaturel.Dtos;

import java.time.LocalDate;
import java.time.LocalTime;

public record SaleListDto (
        String fullName,
        String email,
        Float total,
        LocalDate date,
        LocalTime time
){
}
