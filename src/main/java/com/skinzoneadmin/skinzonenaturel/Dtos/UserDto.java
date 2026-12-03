package com.skinzoneadmin.skinzonenaturel.Dtos;

import com.skinzoneadmin.skinzonenaturel.structures.UserRole;

public record UserDto(
        Integer id,
        String Email,
        String Name,
        String Surname,
        String ContactNumber,
        UserRole Role,
        Boolean Active
) {
}
