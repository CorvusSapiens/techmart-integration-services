package com.comp5348.group06.Bank.repository;

import com.comp5348.group06.Bank.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
