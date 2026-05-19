package com.edutech.user.application;

import com.edutech.user.application.query.SearchStudentsQuery;
import com.edutech.user.application.query.handler.SearchStudentsQueryHandler;
import com.edutech.user.domain.model.Student;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.vo.StudentCode;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.out.StudentRepository;
import com.edutech.user.domain.specification.StudentSearchSpecification;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.domain.pagination.PageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SearchStudentsQueryHandlerTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private SearchStudentsQueryHandler handler;

    @Test
    void search_shouldBuildSpecificationWithFilters() {
        Student student = new Student(
                StudentId.generate(),
                UserId.of(UUID.randomUUID()),
                "Tran Thi B",
                StudentCode.of("SE654321"),
                "Artificial Intelligence",
                "Computing",
                Semester.FALL,
                2025
        );
        when(studentRepository.search(any(StudentSearchSpecification.class), any(PageRequest.class)))
                .thenReturn(PageResult.of(List.of(student), 1, 1, false));

        student.recordGrade("PRJ301", 9.0);
        var result = handler.search(new SearchStudentsQuery(
                "Tran",
                "SE",
                "Artificial Intelligence",
                "Computing",
                3.0,
                PageRequest.of(0, 10)
        ));

        ArgumentCaptor<StudentSearchSpecification> specCaptor = ArgumentCaptor.forClass(StudentSearchSpecification.class);
        verify(studentRepository).search(specCaptor.capture(), any(PageRequest.class));
        StudentSearchSpecification spec = specCaptor.getValue();
        assertThat(spec.isSatisfiedBy(student)).isTrue();
        assertThat(spec.minGpa()).contains(3.0);
        assertThat(result.content()).hasSize(1);
        assertThat(result.content().getFirst().studentCode()).isEqualTo("SE654321");
    }
}
