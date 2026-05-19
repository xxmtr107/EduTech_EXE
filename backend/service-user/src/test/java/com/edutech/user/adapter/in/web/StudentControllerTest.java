package com.edutech.user.adapter.in.web;

import com.edutech.shared.security.JwtVerifier;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.user.adapter.in.web.filter.JwtAuthFilter;
import com.edutech.user.application.command.handler.UpdateStudentProfileCommandHandler;
import com.edutech.user.application.query.handler.SearchStudentsQueryHandler;
import com.edutech.user.common.exception.ForbiddenException;
import com.edutech.user.common.exception.GlobalExceptionHandler;
import com.edutech.user.config.SecurityConfig;
import com.edutech.user.domain.port.in.BulkImportStudentsUseCase;
import com.edutech.user.domain.port.in.GetStudentProfileUseCase;
import com.edutech.user.domain.readmodel.StudentProfileResult;
import com.edutech.user.domain.readmodel.StudentSummaryResult;
import com.edutech.shared.domain.pagination.PageResult;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.enums.StudentStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.security.PublicKey;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = StudentController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthFilter.class}
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private GetStudentProfileUseCase getStudentProfileUseCase;
    @MockBean
    private UpdateStudentProfileCommandHandler updateStudentProfileCommandHandler;
    @MockBean
    private SearchStudentsQueryHandler searchStudentsQueryHandler;
    @MockBean
    private BulkImportStudentsUseCase bulkImportStudentsUseCase;
    @MockBean
    private SecurityContextHelper securityContextHelper;
    @MockBean
    private JwtVerifier jwtVerifier;
    @MockBean
    private PublicKey jwtPublicKey;

    private final UUID studentId = UUID.randomUUID();
    private final UUID authUserId = UUID.randomUUID();

    @Test
    void search_shouldReturnPaginatedResultsForLecturer() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(authUserId));
        when(securityContextHelper.hasRole("LECTURER")).thenReturn(true);
        when(searchStudentsQueryHandler.search(any())).thenReturn(PageResult.of(
                List.of(new StudentSummaryResult(
                        studentId, "Student A", "SE123456", "SE", "Computing", 3.5, StudentStatus.ACTIVE
                )),
                1, 1, false
        ));

        mockMvc.perform(get("/api/v1/students").param("page", "0").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data[0].studentCode").value("SE123456"));
    }

    @Test
    void getById_shouldReturn403WhenStudentViewsOtherProfile() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(authUserId));
        when(securityContextHelper.hasRole("LECTURER")).thenReturn(false);
        when(securityContextHelper.hasRole("ADMIN")).thenReturn(false);
        when(securityContextHelper.hasRole("SUPER_ADMIN")).thenReturn(false);
        when(getStudentProfileUseCase.getByStudentId(eq(studentId), eq(authUserId), eq(false)))
                .thenThrow(new ForbiddenException("You can only view your own student profile"));

        mockMvc.perform(get("/api/v1/students/{id}", studentId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    void getById_shouldReturn200ForOwnProfile() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(authUserId));
        when(securityContextHelper.hasRole("LECTURER")).thenReturn(false);
        when(securityContextHelper.hasRole("ADMIN")).thenReturn(false);
        when(securityContextHelper.hasRole("SUPER_ADMIN")).thenReturn(false);
        when(getStudentProfileUseCase.getByStudentId(eq(studentId), eq(authUserId), eq(false)))
                .thenReturn(sampleProfile());

        mockMvc.perform(get("/api/v1/students/{id}", studentId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName").value("Student A"));
    }

    private StudentProfileResult sampleProfile() {
        return new StudentProfileResult(
                studentId,
                authUserId,
                "Student A",
                "SE123456",
                "SE",
                "Computing",
                Semester.SPRING,
                2026,
                3.5,
                StudentStatus.ACTIVE,
                null,
                null,
                2,
                0.9
        );
    }
}
