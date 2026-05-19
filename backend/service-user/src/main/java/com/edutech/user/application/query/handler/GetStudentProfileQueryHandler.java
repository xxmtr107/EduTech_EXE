package com.edutech.user.application.query.handler;

import com.edutech.user.application.mapper.StudentProfileMapper;
import com.edutech.user.common.exception.ForbiddenException;
import com.edutech.user.common.exception.NotFoundException;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.in.GetStudentProfileUseCase;
import com.edutech.user.domain.port.out.StudentRepository;
import com.edutech.user.domain.readmodel.StudentProfileResult;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@UseCase
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GetStudentProfileQueryHandler implements GetStudentProfileUseCase {

    private final StudentRepository studentRepository;

    @Override
    public StudentProfileResult getByStudentId(UUID studentId, UUID requesterAuthUserId, boolean requesterIsPrivileged) {
        var student = studentRepository.findById(StudentId.of(studentId))
                .orElseThrow(() -> new NotFoundException("Student not found"));
        if (!requesterIsPrivileged && !student.getAuthUserId().value().equals(requesterAuthUserId)) {
            throw new ForbiddenException("You can only view your own student profile");
        }
        return StudentProfileMapper.toProfile(student);
    }

    @Override
    public StudentProfileResult getByAuthUserId(UUID authUserId) {
        var student = studentRepository.findByAuthUserId(UserId.of(authUserId))
                .orElseThrow(() -> new NotFoundException("Student profile not found"));
        return StudentProfileMapper.toProfile(student);
    }
}
