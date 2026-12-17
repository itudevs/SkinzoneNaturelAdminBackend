package com.skinzoneadmin.skinzonenaturel.Expenditure;

import com.skinzoneadmin.skinzonenaturel.Entities.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenditureRepository extends JpaRepository<Expense,Integer> {
    List<Expense> findAllByDeleted(Boolean deleted);
    List<Expense> findTop5ByOrderByTransaction_TransactionDateDesc();
    List<Expense> findAllByTransaction_TransactionDateBetween(LocalDate startDate, LocalDate endDate);
}
