package com.edutech.auth.domain.port.in;

import com.edutech.auth.domain.command.ChangePasswordCommand;

public interface ChangePasswordUseCase {
    void changePassword(ChangePasswordCommand command);
}
