package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailRepository extends JpaRepository<Email, Long> {
}
