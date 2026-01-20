package com.example.generator.service;

import com.example.generator.domain.OutboxMessage;
import com.example.generator.domain.OutboxStatus;
import com.example.generator.repo.OutboxMessageRepository;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

@Component
public class OutboxPublisherJob {
  private static final Logger log = LoggerFactory.getLogger(OutboxPublisherJob.class);

  private final OutboxMessageRepository outboxRepository;
  private final KafkaTemplate<String, String> kafkaTemplate;
  private final TransactionTemplate transactionTemplate;

  public OutboxPublisherJob(
      OutboxMessageRepository outboxRepository,
      KafkaTemplate<String, String> kafkaTemplate,
      PlatformTransactionManager transactionManager) {
    this.outboxRepository = outboxRepository;
    this.kafkaTemplate = kafkaTemplate;
    this.transactionTemplate = new TransactionTemplate(transactionManager);
  }

  @Scheduled(fixedDelay = 500)
  public void publish() {
    List<OutboxMessage> batch = outboxRepository.findTop50ByStatusOrderByCreatedAtAsc(OutboxStatus.NEW);
    for (OutboxMessage msg : batch) {
      try {
        msg.incrementAttempts();
        SendResult<String, String> result =
            kafkaTemplate
                .send(msg.getTopic(), msg.getMessageKey(), msg.getPayload())
                .get(10, TimeUnit.SECONDS);
        msg.markPublished(Instant.now());
        
        transactionTemplate.executeWithoutResult(status -> outboxRepository.save(msg));
        
        log.info(
            "Отправлено из outbox: outboxId={}, topic={}, partition={}, offset={}",
            msg.getId(),
            msg.getTopic(),
            result.getRecordMetadata().partition(),
            result.getRecordMetadata().offset());
      } catch (Exception e) {
        transactionTemplate.executeWithoutResult(status -> outboxRepository.save(msg));
        
        log.warn(
            "Ошибка отправки outbox: outboxId={}, topic={}, attempts={}, error={}",
            msg.getId(),
            msg.getTopic(),
            msg.getAttempts(),
            e.toString());
      }
    }
  }
}

