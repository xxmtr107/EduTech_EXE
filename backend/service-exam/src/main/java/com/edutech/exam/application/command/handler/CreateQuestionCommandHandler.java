package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.CreateQuestionCommand;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.QuestionBank;
import com.edutech.exam.domain.port.out.QuestionBankRepository;
import com.edutech.exam.domain.port.out.QuestionRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class CreateQuestionCommandHandler {

    private final QuestionBankRepository questionBankRepository;
    private final QuestionRepository questionRepository;

    @Transactional
    public UUID handle(CreateQuestionCommand command) {
        QuestionBank bank = questionBankRepository.findById(command.questionBankId())
                .orElseThrow(() -> new NotFoundException("Question bank not found"));

        UUID questionId = UUID.randomUUID();
        Question question = new Question(
                questionId,
                command.type(),
                command.difficulty(),
                command.stem(),
                command.options(),
                command.correctAnswer(),
                command.points()
        );
        questionRepository.save(command.questionBankId(), question);
        bank.addQuestion(question);
        questionBankRepository.save(bank);
        return questionId;
    }
}
