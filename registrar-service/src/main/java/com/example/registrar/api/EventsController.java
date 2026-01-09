package com.example.registrar.api;

import com.example.registrar.domain.RegisteredEvent;
import com.example.registrar.repo.RegisteredEventRepository;
import com.example.registrar.repo.RegisteredEventSpecifications;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventsController {
  private final RegisteredEventRepository repository;

  public EventsController(RegisteredEventRepository repository) {
    this.repository = repository;
  }

  @GetMapping("/events")
  public Page<RegisteredEvent> list(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String source,
      Pageable pageable) {
    return repository.findAll(RegisteredEventSpecifications.filter(from, to, type, source), pageable);
  }
}

