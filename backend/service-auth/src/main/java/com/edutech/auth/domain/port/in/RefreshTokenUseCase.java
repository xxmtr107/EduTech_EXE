package com.edutech.auth.domain.port.in;

import com.edutech.auth.domain.command.RefreshCommand;
import com.edutech.auth.domain.model.vo.AuthTokens;

public interface RefreshTokenUseCase {
    AuthTokens refresh(RefreshCommand command);
}
