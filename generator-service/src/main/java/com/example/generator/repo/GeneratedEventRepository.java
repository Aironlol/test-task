package com.example.generator.repo;

import com.example.generator.domain.EventStatus;
import com.example.generator.domain.GeneratedEvent;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GeneratedEventRepository extends JpaRepository<GeneratedEvent, UUID> {
  long countByStatus(EventStatus status);

  Optional<GeneratedEvent> findById(UUID id);
}

