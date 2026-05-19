package com.edutech.shared.domain.pagination;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PageRequestTest {

    @Test
    void of_shouldCreatePageRequestWithDefaults() {
        PageRequest request = PageRequest.of(0, 20);

        assertThat(request.page()).isZero();
        assertThat(request.size()).isEqualTo(20);
        assertThat(request.sortBy()).isNull();
        assertThat(request.direction()).isNull();
    }

    @Test
    void shouldRejectInvalidPageOrSize() {
        assertThatThrownBy(() -> PageRequest.of(-1, 10))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> PageRequest.of(0, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
