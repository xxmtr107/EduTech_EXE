package com.edutech.shared.domain.pagination;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PageResultTest {

    @Test
    void from_shouldMapSpringPage() {
        Page<String> springPage = new PageImpl<>(
                List.of("a", "b"),
                PageRequest.of(1, 2),
                10
        );

        PageResult<String> result = PageResult.from(springPage);

        assertThat(result.content()).containsExactly("a", "b");
        assertThat(result.totalElements()).isEqualTo(10);
        assertThat(result.totalPages()).isEqualTo(5);
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    void empty_shouldReturnEmptyResult() {
        PageResult<String> result = PageResult.empty();

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        assertThat(result.hasNext()).isFalse();
    }
}
