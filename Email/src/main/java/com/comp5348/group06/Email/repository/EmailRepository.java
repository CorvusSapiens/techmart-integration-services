package com.comp5348.group06.Email.repository;

import com.comp5348.group06.Email.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailRepository extends JpaRepository<Email, Long> {
}
