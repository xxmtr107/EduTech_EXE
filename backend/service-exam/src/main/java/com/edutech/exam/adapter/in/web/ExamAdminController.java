package com.edutech.exam.adapter.in.web;

import com.edutech.exam.adapter.in.web.request.GradeExamRequest;
import com.edutech.exam.application.command.GradeExamCommand;
import com.edutech.exam.application.command.PublishResultCommand;
import com.edutech.exam.application.command.handler.GradeExamCommandHandler;
import com.edutech.exam.application.command.handler.PublishResultCommandHandler;
import com.edutech.exam.common.exception.UnauthorizedException;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.port.out.ExamEventStore;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.domain.DomainEvent;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.shared.security.annotation.RequireRole;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exam")
@RequiredArgsConstructor
@Tag(name = "Exam Admin")
public class ExamAdminController {

    private final ExamSessionRepository sessionRepository;
    private final ExamEventStore eventStore;
    private final PublishResultCommandHandler publishResultCommandHandler;
    private final GradeExamCommandHandler gradeExamCommandHandler;
    private final SecurityContextHelper securityContextHelper;

    @GetMapping("/sessions")
    @RequireRole({"ADMIN", "LECTURER"})
    public ApiResponse<List<ExamSession>> listSessions(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) ExamSessionState state
    ) {
        List<ExamSession> sessions = state != null
                ? sessionRepository.findByState(state)
                : sessionRepository.findAll();
        if (courseId != null) {
            sessions = sessions.stream().filter(s -> s.getCourseId().equals(courseId)).toList();
        }
        if (studentId != null) {
            sessions = sessions.stream().filter(s -> s.getStudentId().equals(studentId)).toList();
        }
        return ApiResponse.ok(sessions);
    }

    @GetMapping("/sessions/{id}/audit-log")
    @RequireRole({"ADMIN", "LECTURER"})
    public ApiResponse<List<DomainEvent>> auditLog(@PathVariable("id") UUID sessionId) {
        return ApiResponse.ok(eventStore.loadBySession(sessionId));
    }

    @PostMapping("/results/{id}/publish")
    @RequireRole({"ADMIN", "LECTURER"})
    public ApiResponse<Void> publishResult(@PathVariable("id") UUID sessionId) {
        publishResultCommandHandler.handle(new PublishResultCommand(sessionId, currentUserId()));
        return ApiResponse.ok(null);
    }

    @PutMapping("/sessions/{id}/grade")
    @RequireRole({"ADMIN", "LECTURER"})
    public ApiResponse<GradingResult> grade(
            @PathVariable("id") UUID sessionId,
            @Valid @RequestBody GradeExamRequest request
    ) {
        GradingResult result = gradeExamCommandHandler.handle(new GradeExamCommand(
                sessionId,
                currentUserId(),
                request.manualScoresByQuestion()
        ));
        return ApiResponse.ok(result);
    }

    private UUID currentUserId() {
        return securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Authentication required"));
    }
}
