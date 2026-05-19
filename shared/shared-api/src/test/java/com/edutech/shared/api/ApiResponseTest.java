package com.edutech.shared.api;

import com.edutech.shared.domain.pagination.PageResult;
import com.edutech.shared.observability.TraceContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ApiResponseTest {

    @AfterEach
    void tearDown() {
        TraceContext.clear();
    }

    @Test
    void ok_shouldReturnSuccessEnvelope() {
        TraceContext.setTraceId("trace-ok");

        ApiResponse<String> response = ApiResponse.ok("hello");

        assertThat(response.success()).isTrue();
        assertThat(response.data()).isEqualTo("hello");
        assertThat(response.error()).isNull();
        assertThat(response.traceId()).isEqualTo("trace-ok");
        assertThat(response.timestamp()).isNotNull();
    }

    @Test
    void error_shouldReturnFailureEnvelope() {
        ErrorResponse error = ErrorResponse.of(ErrorCodes.NOT_FOUND, "Resource missing");

        ApiResponse<Void> response = ApiResponse.error(error);

        assertThat(response.success()).isFalse();
        assertThat(response.data()).isNull();
        assertThat(response.error().code()).isEqualTo(ErrorCodes.NOT_FOUND);
        assertThat(response.error().traceId()).isNotNull();
    }

    @Test
    void paginated_shouldIncludeMeta() {
        PageResult<String> page = PageResult.of(List.of("item"), 1, 1, false);

        ApiResponse<List<String>> response = ApiResponse.paginated(page.content(), page, 0, 20);

        assertThat(response.success()).isTrue();
        assertThat(response.meta()).isNotNull();
        assertThat(response.meta().totalElements()).isEqualTo(1);
        assertThat(response.meta().page()).isZero();
        assertThat(response.meta().size()).isEqualTo(20);
    }
}
