package com.comp5348.group06.Delivery.repository;

import com.comp5348.group06.Delivery.model.Customer;
import com.comp5348.group06.Delivery.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByCustomer(Customer customer);
    Optional<Order> findByOrderIdAndCustomer(long id, Customer customer);
    Optional<Order> findByWarehouseName(Collection<String> warehouseName);
}
