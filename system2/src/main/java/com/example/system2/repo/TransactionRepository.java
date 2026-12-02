package com.example.system2.repo;

import com.example.system2.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionRecord, Long> {

    List<TransactionRecord> findAllByOrderByTimestampDescIdDesc();

    List<TransactionRecord> findByCardLookupHashOrderByTimestampDescIdDesc(String cardLookupHash);
}
