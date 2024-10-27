package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Customer;
import com.comp5348.group06.onlinestore.model.Delivery;
import com.comp5348.group06.onlinestore.model.Item;
import com.comp5348.group06.onlinestore.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    Optional<Delivery> findByExternalDeliveryId(long id);
    List<Delivery> findAllByOrder(Order order);
    Optional<Delivery> findByDeliveryIdAndOrder(long id, Order order);
}
