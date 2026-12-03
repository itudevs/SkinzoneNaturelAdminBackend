package com.skinzoneadmin.skinzonenaturel.Dtos;

import com.skinzoneadmin.skinzonenaturel.structures.UserRole;
import jakarta.persistence.Column;

public record LoginUserDto(
         String Email,
         String Name,
         String Surname,
         String ContactNumber,
         UserRole Role
) {

}
