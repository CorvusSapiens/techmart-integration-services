package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByCustomer(Customer customer);
    Optional<Order> findByOrderIdAndCustomer(long id, Customer customer);
}
