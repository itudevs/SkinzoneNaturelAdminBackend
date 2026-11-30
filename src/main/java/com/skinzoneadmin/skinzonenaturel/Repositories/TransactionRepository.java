package com.skinzoneadmin.skinzonenaturel.Repositories;

import com.skinzoneadmin.skinzonenaturel.Entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction,Integer> {
}
