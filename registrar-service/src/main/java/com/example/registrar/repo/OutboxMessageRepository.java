package com.example.registrar.repo;

import com.example.registrar.domain.OutboxMessage;
import com.example.registrar.domain.OutboxStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, UUID> {
  List<OutboxMessage> findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus status);
}

