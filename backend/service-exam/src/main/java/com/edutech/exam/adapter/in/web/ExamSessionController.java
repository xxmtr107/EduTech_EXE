package com.edutech.exam.adapter.in.web;

import com.edutech.exam.adapter.in.web.request.SaveAnswerRequest;
import com.edutech.exam.adapter.in.web.request.StartExamRequest;
import com.edutech.exam.adapter.in.web.response.StartExamResponse;
import com.edutech.exam.application.command.SaveAnswerCommand;
import com.edutech.exam.application.command.StartExamCommand;
import com.edutech.exam.application.command.SubmitExamCommand;
import com.edutech.exam.application.command.handler.SaveAnswerCommandHandler;
import com.edutech.exam.application.command.handler.StartExamCommandHandler;
import com.edutech.exam.application.command.handler.SubmitExamCommandHandler;
import com.edutech.exam.application.query.GetExamResultQuery;
import com.edutech.exam.application.query.handler.GetExamResultQueryHandler;
import com.edutech.exam.common.exception.UnauthorizedException;
import com.edutech.exam.domain.readmodel.ExamResultView;
import com.edutech.exam.domain.readmodel.SaveAnswerResult;
import com.edutech.shared.api.ApiResponse;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exam/sessions")
@RequiredArgsConstructor
@Tag(name = "Exam Sessions")
@RequireRole("STUDENT")
public class ExamSessionController {

    private final StartExamCommandHandler startExamCommandHandler;
    private final SaveAnswerCommandHandler saveAnswerCommandHandler;
    private final SubmitExamCommandHandler submitExamCommandHandler;
    private final GetExamResultQueryHandler getExamResultQueryHandler;
    private final SecurityContextHelper securityContextHelper;

    @PostMapping("/start")
    public ApiResponse<StartExamResponse> start(@Valid @RequestBody StartExamRequest request) {
        UUID studentId = currentUserId();
        var result = startExamCommandHandler.handle(new StartExamCommand(
                studentId,
                request.examTemplateId(),
                request.courseId(),
                request.deviceId(),
                request.ssid(),
                request.clientIp()
        ));
        return ApiResponse.ok(StartExamResponse.from(result));
    }

    @PutMapping("/{id}/answers")
    public ApiResponse<SaveAnswerResult> saveAnswer(
            @PathVariable("id") UUID sessionId,
            @Valid @RequestBody SaveAnswerRequest request
    ) {
        UUID studentId = currentUserId();
        SaveAnswerResult result = saveAnswerCommandHandler.handle(new SaveAnswerCommand(
                sessionId,
                studentId,
                request.questionId(),
                request.answer(),
                request.idempotencyKey()
        ));
        return ApiResponse.ok(result);
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Void> submit(@PathVariable("id") UUID sessionId) {
        submitExamCommandHandler.handle(new SubmitExamCommand(sessionId, currentUserId()));
        return ApiResponse.ok(null);
    }

    @GetMapping("/{id}/result")
    public ApiResponse<ExamResultView> getResult(@PathVariable("id") UUID sessionId) {
        ExamResultView view = getExamResultQueryHandler.handle(
                new GetExamResultQuery(sessionId, currentUserId())
        );
        return ApiResponse.ok(view);
    }

    private UUID currentUserId() {
        return securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Authentication required"));
    }
}
