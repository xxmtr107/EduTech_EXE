package com.edutech.exam.application.event;

import com.edutech.exam.domain.event.GradingCompletedEvent;
import com.edutech.exam.domain.model.enums.ExamSessionState;
import com.edutech.exam.domain.port.out.ExamResultViewRepository;
import com.edutech.exam.domain.readmodel.ExamResultView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GradingCompletedEventHandler {

    private final ExamResultViewRepository examResultViewRepository;

    @Transactional
    public void handle(GradingCompletedEvent event) {
        var grading = event.gradingResult();
        ExamResultView view = new ExamResultView(
                event.sessionId(),
                event.studentId(),
                event.courseId(),
                null,
                ExamSessionState.GRADED,
                grading,
                grading.letterGrade(),
                grading.totalScore(),
                grading.maxScore(),
                grading.percentage(),
                null,
                false
        );
        examResultViewRepository.upsert(view);
    }
}
