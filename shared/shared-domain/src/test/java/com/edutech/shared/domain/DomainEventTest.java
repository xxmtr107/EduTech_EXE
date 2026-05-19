package com.edutech.shared.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventTest {

    @Test
    void of_shouldCreateEventWithDefaults() {
        DomainEvent event = DomainEvent.of("session-123");

        assertThat(event.aggregateId()).isEqualTo("session-123");
        assertThat(event.eventId()).isNotNull();
        assertThat(event.occurredAt()).isNotNull();
        assertThat(event.eventVersion()).isEqualTo(1);
    }
}
