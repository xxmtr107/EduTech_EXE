package com.edutech.auth.domain.port.in;

import com.edutech.auth.domain.command.LogoutCommand;

public interface LogoutUseCase {
    void logout(LogoutCommand command);
}
