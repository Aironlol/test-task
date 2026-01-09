package com.example.registrar.repo;

import com.example.registrar.domain.RegisteredEvent;
import java.time.Instant;
import org.springframework.data.jpa.domain.Specification;

public final class RegisteredEventSpecifications {
  private RegisteredEventSpecifications() {}

  public static Specification<RegisteredEvent> filter(
      Instant from, Instant to, String type, String source) {
    return (root, query, cb) -> {
      var predicate = cb.conjunction();
      if (from != null) {
        predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("occurredAt"), from));
      }
      if (to != null) {
        predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("occurredAt"), to));
      }
      if (type != null && !type.isBlank()) {
        predicate = cb.and(predicate, cb.equal(root.get("eventType"), type));
      }
      if (source != null && !source.isBlank()) {
        predicate = cb.and(predicate, cb.equal(root.get("sourceService"), source));
      }
      return predicate;
    };
  }
}

