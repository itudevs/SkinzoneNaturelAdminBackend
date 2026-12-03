package com.skinzoneadmin.skinzonenaturel.Sales;

import com.skinzoneadmin.skinzonenaturel.Entities.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SaleRepository extends JpaRepository<Sale, Integer> {
    List<Sale> findAllByClient_Id(Integer clientId);
    Optional<Sale> findByClient_Email(String clientEmail);
    List<Sale> findAllByTransaction_TransactionDateBetween(
            LocalDate startDate,
            LocalDate endDate
    );
}
