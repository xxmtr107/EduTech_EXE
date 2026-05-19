package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.command.GradeExamCommand;
import com.edutech.exam.domain.model.vo.GradingResult;

public interface GradeExamUseCase {

    GradingResult grade(GradeExamCommand command);
}
