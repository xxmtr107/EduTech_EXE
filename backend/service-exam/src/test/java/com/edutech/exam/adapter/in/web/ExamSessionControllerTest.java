package com.edutech.exam.adapter.in.web;

import com.edutech.exam.adapter.in.web.filter.JwtAuthFilter;
import com.edutech.exam.application.command.handler.SaveAnswerCommandHandler;
import com.edutech.exam.application.command.handler.StartExamCommandHandler;
import com.edutech.exam.application.command.handler.SubmitExamCommandHandler;
import com.edutech.exam.application.query.handler.GetExamResultQueryHandler;
import com.edutech.exam.common.exception.GlobalExceptionHandler;
import com.edutech.exam.config.SecurityConfig;
import com.edutech.exam.domain.model.vo.EncryptedContent;
import com.edutech.exam.domain.readmodel.SaveAnswerResult;
import com.edutech.exam.domain.readmodel.StartExamResult;
import com.edutech.shared.security.JwtVerifier;
import com.edutech.shared.security.SecurityContextHelper;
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
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = ExamSessionController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SecurityConfig.class, JwtAuthFilter.class}
        )
)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ExamSessionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StartExamCommandHandler startExamCommandHandler;
    @MockBean
    private SaveAnswerCommandHandler saveAnswerCommandHandler;
    @MockBean
    private SubmitExamCommandHandler submitExamCommandHandler;
    @MockBean
    private GetExamResultQueryHandler getExamResultQueryHandler;
    @MockBean
    private SecurityContextHelper securityContextHelper;
    @MockBean
    private JwtVerifier jwtVerifier;
    @MockBean
    private PublicKey jwtPublicKey;

    private final UUID studentId = UUID.randomUUID();
    private final UUID sessionId = UUID.randomUUID();

    @Test
    void start_returnsSession() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        UUID templateId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(startExamCommandHandler.handle(any())).thenReturn(new StartExamResult(
                sessionId,
                templateId,
                courseId,
                Instant.now().plusSeconds(3600),
                List.of(new StartExamResult.ExamQuestionView(
                        UUID.randomUUID(),
                        1,
                        "MCQ",
                        new EncryptedContent(new byte[]{1}, new byte[]{2}, new byte[]{3})
                )),
                false
        ));

        mockMvc.perform(post("/api/v1/exam/sessions/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "examTemplateId": "%s",
                                  "courseId": "%s",
                                  "deviceId": "device-1",
                                  "ssid": "campus",
                                  "clientIp": "10.0.0.1"
                                }
                                """.formatted(templateId, courseId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sessionId").value(sessionId.toString()));
    }

    @Test
    void saveAnswer_returnsResult() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        UUID questionId = UUID.randomUUID();
        when(saveAnswerCommandHandler.handle(any())).thenReturn(
                new SaveAnswerResult(UUID.randomUUID(), sessionId, questionId, Instant.now(), false)
        );

        mockMvc.perform(put("/api/v1/exam/sessions/{id}/answers", sessionId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "questionId": "%s",
                                  "answer": "B",
                                  "idempotencyKey": "idem-1"
                                }
                                """.formatted(questionId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sessionId").value(sessionId.toString()));
    }

    @Test
    void submit_returnsOk() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));

        mockMvc.perform(post("/api/v1/exam/sessions/{id}/submit", sessionId))
                .andExpect(status().isOk());
    }

    @Test
    void getResult_returnsView() throws Exception {
        when(securityContextHelper.getCurrentUserId()).thenReturn(Optional.of(studentId));
        when(getExamResultQueryHandler.handle(any())).thenReturn(
                new com.edutech.exam.domain.readmodel.ExamResultView(
                        sessionId, studentId, UUID.randomUUID(), UUID.randomUUID(),
                        com.edutech.exam.domain.model.enums.ExamSessionState.GRADED,
                        null, null, 8.0, 10.0, 80.0, null, false
                )
        );

        mockMvc.perform(get("/api/v1/exam/sessions/{id}/result", sessionId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sessionId").value(sessionId.toString()));
    }
}
