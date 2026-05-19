package com.edutech.exam.domain.port.in;

import com.edutech.exam.domain.command.AutoSubmitCommand;

public interface AutoSubmitUseCase {

    void autoSubmit(AutoSubmitCommand command);
}
