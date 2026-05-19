package com.edutech.user.application.query.handler;

import com.edutech.user.application.mapper.StudentProfileMapper;
import com.edutech.user.application.query.SearchStudentsQuery;
import com.edutech.user.domain.port.in.SearchStudentsUseCase;
import com.edutech.user.domain.port.out.StudentRepository;
import com.edutech.user.domain.readmodel.StudentSummaryResult;
import com.edutech.user.domain.specification.StudentSearchSpecification;
import com.edutech.shared.domain.UseCase;
import com.edutech.shared.domain.pagination.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SearchStudentsQueryHandler implements SearchStudentsUseCase {

    private final StudentRepository studentRepository;

    public PageResult<StudentSummaryResult> search(SearchStudentsQuery query) {
        return search(
                query.nameContains(),
                query.studentCodeContains(),
                query.major(),
                query.faculty(),
                query.minGpa(),
                query.pageRequest()
        );
    }

    @Override
    public PageResult<StudentSummaryResult> search(
            String nameContains,
            String studentCodeContains,
            String major,
            String faculty,
            Double minGpa,
            com.edutech.shared.domain.pagination.PageRequest pageRequest
    ) {
        var specification = StudentSearchSpecification.of(
                nameContains, studentCodeContains, major, faculty, minGpa
        );
        PageResult<com.edutech.user.domain.model.Student> page = studentRepository.search(specification, pageRequest);
        return PageResult.of(
                page.content().stream().map(StudentProfileMapper::toSummary).toList(),
                page.totalElements(),
                page.totalPages(),
                page.hasNext()
        );
    }
}
