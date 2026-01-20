package com.example.registrar.mapper;

import com.example.registrar.domain.RegisteredEvent;
import com.example.registrar.messaging.EventCreatedMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.Instant;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, imports = {Instant.class})
public interface EventMapper {

    @Mapping(target = "registeredAt", expression = "java(Instant.now())")
    @Mapping(target = "ackEnqueued", constant = "false")
    RegisteredEvent toEntity(EventCreatedMessage message);
}
