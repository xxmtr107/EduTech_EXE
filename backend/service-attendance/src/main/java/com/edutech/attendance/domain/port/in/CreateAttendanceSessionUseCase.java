package com.edutech.attendance.domain.port.in;

import com.edutech.attendance.application.command.CreateAttendanceSessionCommand;

import java.util.UUID;

public interface CreateAttendanceSessionUseCase {

    UUID create(CreateAttendanceSessionCommand command);
}
