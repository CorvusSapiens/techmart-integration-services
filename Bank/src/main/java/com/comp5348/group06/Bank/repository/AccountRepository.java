package com.comp5348.group06.Bank.repository;

import com.comp5348.group06.Bank.model.Account;
import com.comp5348.group06.Bank.model.Customer;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    // Spring Data JPA will automatically generate the implementation.
    // Find more about it at https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
    Optional<Account> findByIdAndCustomer(long id, Customer customer);
    @Query("SELECT a FROM Account a WHERE a.accountId = :id")
    Optional<Account> findByIdWithOptimisticLock(Long id);

    @Query("SELECT a FROM Account a WHERE a.accountId = :id")
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findByIdWithPessimisticUpdateLock(Long id);
}