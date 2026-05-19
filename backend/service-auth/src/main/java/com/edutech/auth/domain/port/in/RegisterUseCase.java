package com.edutech.auth.domain.port.in;

import com.edutech.auth.domain.command.RegisterCommand;
import com.edutech.auth.domain.model.vo.UserId;

public interface RegisterUseCase {
    UserId register(RegisterCommand command);
}
