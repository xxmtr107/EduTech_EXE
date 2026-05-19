package com.edutech.user.application.command.handler;

import com.edutech.user.application.command.UpdateLecturerProfileCommand;
import com.edutech.user.common.exception.NotFoundException;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.in.UpdateLecturerProfileUseCase;
import com.edutech.user.domain.port.out.LecturerRepository;
import com.edutech.user.domain.port.out.UserEventPublisher;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@UseCase
@RequiredArgsConstructor
public class UpdateLecturerProfileCommandHandler implements UpdateLecturerProfileUseCase {

    private final LecturerRepository lecturerRepository;
    private final UserEventPublisher userEventPublisher;

    @Transactional
    public void handle(UpdateLecturerProfileCommand command) {
        update(command.authUserId(), command.bio(), command.officeHours());
    }

    @Override
    @Transactional
    public void update(java.util.UUID authUserId, String bio, String officeHours) {
        var lecturer = lecturerRepository.findByAuthUserId(UserId.of(authUserId))
                .orElseThrow(() -> new NotFoundException("Lecturer profile not found"));
        lecturer.updateProfile(bio, officeHours);
        lecturerRepository.save(lecturer);
        lecturer.popEvents().forEach(userEventPublisher::publish);
    }
}
