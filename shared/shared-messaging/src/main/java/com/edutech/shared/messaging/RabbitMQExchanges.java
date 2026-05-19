package com.edutech.shared.messaging;

public interface RabbitMQExchanges {

    String EXAM_EXCHANGE = "edutech.exam";
    String ATTENDANCE_EXCHANGE = "edutech.attendance";
    String NOTIFICATION_EXCHANGE = "edutech.notification";
    String COURSE_EXCHANGE = "edutech.course";
    String ASSIGNMENT_EXCHANGE = "edutech.assignment";

    String EXAM_SUBMITTED = "exam.submitted";
    String GRADE_PUBLISHED = "grade.published";
    String ATTENDANCE_CHECKED_IN = "attendance.checked-in";
    String MATERIAL_UPLOADED = "material.uploaded";
    String VIOLATION_DETECTED = "violation.detected";
    String NOTIFICATION_SEND = "notification.send";
}
