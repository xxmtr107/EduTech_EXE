package com.edutech.exam.adapter.in.web;

import com.edutech.exam.application.command.CreateQuestionCommand;
import com.edutech.exam.application.command.handler.CreateQuestionCommandHandler;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.QuestionBank;
import com.edutech.exam.domain.port.out.QuestionBankRepository;
import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.security.annotation.RequireRole;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/exam/banks")
@RequiredArgsConstructor
@Tag(name = "Question Banks")
@RequireRole({"LECTURER", "ADMIN"})
public class QuestionBankController {

    private final QuestionBankRepository questionBankRepository;
    private final CreateQuestionCommandHandler createQuestionCommandHandler;

    @PostMapping
    public ApiResponse<QuestionBank> createBank(@Valid @RequestBody CreateBankRequest request) {
        UUID bankId = UUID.randomUUID();
        QuestionBank bank = new QuestionBank(bankId, request.courseId(), request.name(), List.of());
        return ApiResponse.ok(questionBankRepository.save(bank));
    }

    @GetMapping("/{bankId}")
    public ApiResponse<QuestionBank> getBank(@PathVariable UUID bankId) {
        return ApiResponse.ok(questionBankRepository.findById(bankId)
                .orElseThrow(() -> new NotFoundException("Question bank not found")));
    }

    @PostMapping("/{bankId}/questions")
    public ApiResponse<UUID> addQuestion(
            @PathVariable UUID bankId,
            @Valid @RequestBody CreateQuestionCommand command
    ) {
        UUID questionId = createQuestionCommandHandler.handle(
                new CreateQuestionCommand(
                        bankId,
                        command.type(),
                        command.difficulty(),
                        command.stem(),
                        command.options(),
                        command.correctAnswer(),
                        command.points()
                )
        );
        return ApiResponse.ok(questionId);
    }

    @PostMapping("/{bankId}/generate-preview")
    public ApiResponse<List<Question>> generatePreview(
            @PathVariable UUID bankId,
            @RequestParam(defaultValue = "10") int count
    ) {
        QuestionBank bank = questionBankRepository.findById(bankId)
                .orElseThrow(() -> new NotFoundException("Question bank not found"));
        return ApiResponse.ok(bank.generateExam(count, null));
    }

    public record CreateBankRequest(
            @NotNull UUID courseId,
            @NotBlank String name
    ) {
    }
}
