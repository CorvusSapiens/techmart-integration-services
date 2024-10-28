package com.comp5348.group06.onlinestore.repository;

import com.comp5348.group06.onlinestore.model.Log;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LogRepository extends JpaRepository<Log, Long> {
}
