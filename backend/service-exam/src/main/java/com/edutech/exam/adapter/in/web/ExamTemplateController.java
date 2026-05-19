package com.edutech.exam.adapter.in.web;

import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.ExamTemplate;
import com.edutech.exam.domain.port.out.ExamTemplateRepository;
import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.annotation.RequireRole;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exam/templates")
@RequiredArgsConstructor
@Tag(name = "Exam Templates")
@RequireRole("ADMIN")
public class ExamTemplateController {

    private final ExamTemplateRepository examTemplateRepository;

    @PostMapping
    public ApiResponse<ExamTemplate> create(@Valid @RequestBody UpsertTemplateRequest request) {
        UUID id = UUID.randomUUID();
        ExamTemplate template = new ExamTemplate(
                id,
                request.courseId(),
                request.questionBankId(),
                request.title(),
                request.durationMinutes(),
                request.questionCount(),
                request.scheduledStart(),
                request.scheduledEnd(),
                request.published()
        );
        return ApiResponse.ok(examTemplateRepository.save(template));
    }

    @PutMapping("/{id}")
    public ApiResponse<ExamTemplate> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpsertTemplateRequest request
    ) {
        examTemplateRepository.findById(id).orElseThrow(() -> new NotFoundException("Template not found"));
        ExamTemplate template = new ExamTemplate(
                id,
                request.courseId(),
                request.questionBankId(),
                request.title(),
                request.durationMinutes(),
                request.questionCount(),
                request.scheduledStart(),
                request.scheduledEnd(),
                request.published()
        );
        return ApiResponse.ok(examTemplateRepository.save(template));
    }

    @GetMapping("/{id}")
    public ApiResponse<ExamTemplate> get(@PathVariable UUID id) {
        return ApiResponse.ok(examTemplateRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Template not found")));
    }

    @GetMapping
    public ApiResponse<List<ExamTemplate>> listByCourse(@RequestParam @NotNull UUID courseId) {
        return ApiResponse.ok(examTemplateRepository.findByCourseId(courseId));
    }

    public record UpsertTemplateRequest(
            @NotNull UUID courseId,
            @NotNull UUID questionBankId,
            @NotBlank String title,
            @Positive int durationMinutes,
            @Positive int questionCount,
            @NotNull Instant scheduledStart,
            @NotNull Instant scheduledEnd,
            boolean published
    ) {
    }
}
