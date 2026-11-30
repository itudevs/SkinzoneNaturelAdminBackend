package com.skinzoneadmin.skinzonenaturel.Dtos;

import com.skinzoneadmin.skinzonenaturel.Entities.Client;
import com.skinzoneadmin.skinzonenaturel.Entities.Transaction;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.util.List;

public record SaleDto(
        Float saleTotal,
        List<Integer> services,

        ClientDto client
) {
}
