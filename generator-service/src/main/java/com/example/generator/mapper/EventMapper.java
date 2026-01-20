package com.example.generator.mapper;

import com.example.generator.domain.GeneratedEvent;
import com.example.generator.messaging.EventCreatedMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EventMapper {

    @Mapping(target = "eventId", source = "id")
    @Mapping(target = "sourceService", source = "creatorService")
    EventCreatedMessage toMessage(GeneratedEvent event);
}
