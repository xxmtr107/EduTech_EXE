package com.edutech.user.domain.port.in;

import com.edutech.user.domain.readmodel.StudentProfileResult;

import java.util.UUID;

public interface GetStudentProfileUseCase {

    StudentProfileResult getByStudentId(UUID studentId, UUID requesterAuthUserId, boolean requesterIsPrivileged);

    StudentProfileResult getByAuthUserId(UUID authUserId);
}
