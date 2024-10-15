package com.comp5348.Practice_06_Group_06.repository;

import com.comp5348.Practice_06_Group_06.model.Email;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailRepository extends JpaRepository<Email, Long> {
}
