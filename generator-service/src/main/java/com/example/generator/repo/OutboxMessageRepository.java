package com.example.generator.repo;

import com.example.generator.domain.OutboxMessage;
import com.example.generator.domain.OutboxStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {
  List<OutboxMessage> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}

