package com.edutech.user.application.command.handler;

import com.edutech.user.application.command.UpdateStudentProfileCommand;
import com.edutech.user.common.exception.NotFoundException;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.in.UpdateStudentProfileUseCase;
import com.edutech.user.domain.port.out.StudentRepository;
import com.edutech.user.domain.port.out.UserEventPublisher;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
public class UpdateStudentProfileCommandHandler implements UpdateStudentProfileUseCase {

    private final StudentRepository studentRepository;
    private final UserEventPublisher userEventPublisher;

    @Transactional
    public void handle(UpdateStudentProfileCommand command) {
        update(command.authUserId(), command.phone(), command.avatarUrl());
    }

    @Override
    @Transactional
    public void update(java.util.UUID authUserId, String phone, String avatarUrl) {
        var student = studentRepository.findByAuthUserId(UserId.of(authUserId))
                .orElseThrow(() -> new NotFoundException("Student profile not found"));
        student.updateProfile(phone, avatarUrl);
        studentRepository.save(student);
        student.popEvents().forEach(userEventPublisher::publish);
    }
}
