package com.skinzoneadmin.skinzonenaturel.Expenditure;

import com.skinzoneadmin.skinzonenaturel.Entities.Expense;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenditureRepository extends JpaRepository<Expense,Integer> {
    List<Expense> findAllByDeleted(Boolean deleted);
}
