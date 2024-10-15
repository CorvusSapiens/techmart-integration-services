package com.comp5348.Practice_06_Group_06.repository;

import com.comp5348.Practice_06_Group_06.model.Customer;
import com.comp5348.Practice_06_Group_06.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    Order findByIdAAndCustomer(long id, Customer customer);
}
