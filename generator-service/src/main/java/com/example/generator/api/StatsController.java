package com.example.generator.api;

import com.example.generator.api.dto.StatsResponse;
import com.example.generator.domain.EventStatus;
import com.example.generator.repo.GeneratedEventRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatsController {
  private final GeneratedEventRepository eventRepository;

  public StatsController(GeneratedEventRepository eventRepository) {
    this.eventRepository = eventRepository;
  }

  @GetMapping("/stats")
  public StatsResponse stats() {
    long total = eventRepository.count();
    long acked = eventRepository.countByStatus(EventStatus.ACKED);
    long pending = eventRepository.countByStatus(EventStatus.NEW);
    return new StatsResponse(total, acked, pending);
  }
}

