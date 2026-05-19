package com.edutech.user.application.query.handler;

import com.edutech.user.application.mapper.LecturerProfileMapper;
import com.edutech.user.common.exception.ForbiddenException;
import com.edutech.user.common.exception.NotFoundException;
import com.edutech.user.domain.model.vo.LecturerId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.in.GetLecturerProfileUseCase;
import com.edutech.user.domain.port.out.LecturerRepository;
import com.edutech.user.domain.readmodel.LecturerProfileResult;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetLecturerProfileQueryHandler implements GetLecturerProfileUseCase {

    private final LecturerRepository lecturerRepository;

    @Override
    public LecturerProfileResult getByLecturerId(UUID lecturerId, UUID requesterAuthUserId, boolean requesterIsPrivileged) {
        var lecturer = lecturerRepository.findById(LecturerId.of(lecturerId))
                .orElseThrow(() -> new NotFoundException("Lecturer not found"));
        if (!requesterIsPrivileged && !lecturer.getAuthUserId().value().equals(requesterAuthUserId)) {
            throw new ForbiddenException("You can only view your own lecturer profile");
        }
        return LecturerProfileMapper.toProfile(lecturer);
    }

    @Override
    public LecturerProfileResult getByAuthUserId(UUID authUserId) {
        var lecturer = lecturerRepository.findByAuthUserId(UserId.of(authUserId))
                .orElseThrow(() -> new NotFoundException("Lecturer profile not found"));
        return LecturerProfileMapper.toProfile(lecturer);
    }
}
