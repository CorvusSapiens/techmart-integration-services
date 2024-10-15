package com.comp5348.Practice_06_Group_06.repository;

import com.comp5348.Practice_06_Group_06.model.Delivery;
import com.comp5348.Practice_06_Group_06.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
}
