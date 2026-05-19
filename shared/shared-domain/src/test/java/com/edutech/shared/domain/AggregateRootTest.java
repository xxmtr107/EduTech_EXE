package com.edutech.shared.domain;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AggregateRootTest {

    @Test
    void registerEvent_shouldAccumulateUntilPopped() {
        TestAggregate aggregate = new TestAggregate();
        DomainEvent first = DomainEvent.of("agg-1");
        DomainEvent second = DomainEvent.of("agg-1");

        aggregate.registerEvent(first);
        aggregate.registerEvent(second);

        assertThat(aggregate.peekEvents()).hasSize(2);

        List<DomainEvent> popped = aggregate.popEvents();

        assertThat(popped).containsExactly(first, second);
        assertThat(aggregate.popEvents()).isEmpty();
        assertThat(aggregate.peekEvents()).isEmpty();
    }

    static class TestAggregate extends AggregateRoot {
    }
}
