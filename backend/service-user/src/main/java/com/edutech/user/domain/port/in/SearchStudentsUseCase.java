package com.edutech.user.domain.port.in;

import com.edutech.user.domain.readmodel.StudentSummaryResult;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;

public interface SearchStudentsUseCase {

    PageResult<StudentSummaryResult> search(
            String nameContains,
            String studentCodeContains,
            String major,
            String faculty,
            Double minGpa,
            PageRequest pageRequest
    );
}
