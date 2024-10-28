package com.comp5348.group06.Bank.repository;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.TransactionRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRecordRepository extends JpaRepository<TransactionRecord, Long> {
//    Optional<TransactionRecord> findByAccountIdAndFromAccount(long id, Account fromAccount);
//    Optional<TransactionRecord> findByAccountIdAndToAccount(long id, Account toAccount);
}
