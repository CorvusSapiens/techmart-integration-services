package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Delivery;
import com.comp5348.group06.onlinestore.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailRepository extends JpaRepository<Email, Long> {
    Optional<Email> findByExternalDeliveryId(long id);
}
