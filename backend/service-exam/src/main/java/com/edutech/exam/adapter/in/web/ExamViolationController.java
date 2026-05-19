package com.edutech.exam.adapter.in.web;

import com.edutech.exam.adapter.in.web.request.ReportViolationRequest;
import com.edutech.exam.application.command.ReportViolationCommand;
import com.edutech.exam.application.command.handler.ReportViolationCommandHandler;
import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.annotation.RequireRole;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exam/sessions")
@RequiredArgsConstructor
@Tag(name = "Exam Violations")
@RequireRole("MONITORING")
public class ExamViolationController {

    private final ReportViolationCommandHandler reportViolationCommandHandler;

    @PostMapping("/{id}/violations")
    public ApiResponse<Void> reportViolation(
            @PathVariable("id") UUID sessionId,
            @Valid @RequestBody ReportViolationRequest request
    ) {
        reportViolationCommandHandler.handle(new ReportViolationCommand(
                sessionId,
                request.studentId(),
                request.violationType()
        ));
        return ApiResponse.ok(null);
    }
}
