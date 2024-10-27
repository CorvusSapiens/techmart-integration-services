package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Order;
import com.comp5348.group06.onlinestore.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByExternalPaymentId(long id);
    List<Payment> findAllByCustomer(Customer customer);
    Optional<Payment> findByPaymentIdAndCustomer(long id, Customer customer);
}
