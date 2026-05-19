package com.edutech.auth.domain.port.in;

import com.edutech.auth.domain.command.LoginCommand;
import com.edutech.auth.domain.model.vo.AuthTokens;

public interface LoginUseCase {
    AuthTokens login(LoginCommand command);
}
