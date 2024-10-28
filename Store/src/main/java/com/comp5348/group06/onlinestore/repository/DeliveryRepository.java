package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.CustomerOrder;
import com.comp5348.group06.onlinestore.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findAllByCustomerOrder(CustomerOrder customerOrder);
    Optional<Delivery> findByDeliveryIdAndCustomerOrder(long id, CustomerOrder customerOrder);
}
