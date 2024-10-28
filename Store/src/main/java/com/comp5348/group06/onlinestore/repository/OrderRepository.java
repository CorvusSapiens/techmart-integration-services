package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.CustomerOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
    List<CustomerOrder> findAllByCustomer(Customer customer);
    Optional<CustomerOrder> findByOrderIdAndCustomer(long id, Customer customer);
}
