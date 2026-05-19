package com.edutech.attendance.domain.port.in;

import com.edutech.attendance.domain.command.CheckInCommand;
import com.edutech.attendance.domain.readmodel.AttendanceResult;

public interface CheckInUseCase {

    AttendanceResult checkIn(CheckInCommand command);
}
