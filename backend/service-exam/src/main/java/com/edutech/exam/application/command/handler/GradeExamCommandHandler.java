package com.edutech.exam.application.command.handler;

import com.edutech.exam.application.command.GradeExamCommand;
import com.edutech.exam.application.saga.GradingSessionSaga;
import com.edutech.exam.common.exception.BusinessException;
import com.edutech.exam.common.exception.NotFoundException;
import com.edutech.exam.domain.model.Answer;
import com.edutech.exam.domain.model.ExamSession;
import com.edutech.exam.domain.model.Question;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.model.vo.ExamScore;
import com.edutech.exam.domain.model.vo.GradingResult;
import com.edutech.exam.domain.port.in.GradeExamUseCase;
import com.edutech.exam.domain.port.out.AnswerRepository;
import com.edutech.exam.domain.port.out.ExamSessionRepository;
import com.edutech.exam.domain.port.out.QuestionRepository;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class GradeExamCommandHandler implements GradeExamUseCase {

    private final ExamSessionRepository sessionRepository;
    private final AnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final GradingSessionSaga gradingSessionSaga;

    @Transactional
    public GradingResult handle(GradeExamCommand command) {
        return grade(new com.edutech.exam.domain.command.GradeExamCommand(
                command.sessionId(),
                command.graderId(),
                command.manualScoresByQuestion()
        ));
    }

    @Override
    @Transactional
    public GradingResult grade(com.edutech.exam.domain.command.GradeExamCommand command) {
        ExamSession session = sessionRepository.findById(command.sessionId())
                .orElseThrow(() -> new NotFoundException("Exam session not found"));

        if (session.getState() != ExamSessionState.GRADING) {
            throw new BusinessException("Session is not awaiting manual grading");
        }

        List<Answer> answers = answerRepository.findBySessionId(command.sessionId());
        for (Map.Entry<UUID, ExamScore> entry : command.manualScoresByQuestion().entrySet()) {
            Answer answer = answers.stream()
                    .filter(a -> a.getQuestionId().equals(entry.getKey()))
                    .findFirst()
                    .orElseThrow(() -> new NotFoundException("Answer not found for question " + entry.getKey()));
            answer.gradeManually(entry.getValue().earned());
            answerRepository.save(answer);
        }

        List<UUID> questionIds = answers.stream().map(Answer::getQuestionId).distinct().toList();
        List<Question> questions = questionRepository.findByIds(questionIds);

        boolean allEssaysGraded = questions.stream()
                .filter(Question::requiresManualGrading)
                .allMatch(q -> answers.stream()
                        .filter(a -> a.getQuestionId().equals(q.getQuestionId()))
                        .anyMatch(a -> a.getManualScore() != null));

        if (!allEssaysGraded) {
            throw new BusinessException("Not all essay questions have been graded");
        }

        return gradingSessionSaga.completeManualGrading(command.sessionId(), questions, answers);
    }
}
