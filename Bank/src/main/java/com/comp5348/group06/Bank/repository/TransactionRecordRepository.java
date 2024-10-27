package com.comp5348.group06.Bank.repository;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
    Optional<TransactionRecord> findByIdAndFromAccount(long id, Account fromAccount);
    Optional<TransactionRecord> findByIdAndToAccount(long id, Account toAccount);
}
