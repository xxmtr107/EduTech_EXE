package com.edutech.user.domain.port.in;

import com.edutech.user.domain.readmodel.LecturerProfileResult;

import java.util.UUID;

public interface GetLecturerProfileUseCase {

    LecturerProfileResult getByLecturerId(UUID lecturerId, UUID requesterAuthUserId, boolean requesterIsPrivileged);

    LecturerProfileResult getByAuthUserId(UUID authUserId);
}
