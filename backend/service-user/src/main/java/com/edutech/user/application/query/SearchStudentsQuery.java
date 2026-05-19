package com.edutech.user.application.query;

import com.edutech.shared.domain.pagination.PageRequest;

public record SearchStudentsQuery(
        String nameContains,
        String studentCodeContains,
        String major,
        String faculty,
        Double minGpa,
        PageRequest pageRequest
) {
}
