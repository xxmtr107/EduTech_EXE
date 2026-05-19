package com.edutech.user.application.command.handler;

import com.edutech.user.domain.event.StudentsBulkImportedEvent;
import com.edutech.user.domain.model.Student;
import com.edutech.user.domain.model.enums.Semester;
import com.edutech.user.domain.model.vo.StudentCode;
import com.edutech.user.domain.model.vo.StudentId;
import com.edutech.user.domain.model.vo.UserId;
import com.edutech.user.domain.port.in.BulkImportStudentsUseCase;
import com.edutech.user.domain.port.out.AuthUserLookupPort;
import com.edutech.user.domain.port.out.StudentRepository;
import com.edutech.user.domain.port.out.UserEventPublisher;
import com.edutech.user.common.exception.BusinessException;
import com.edutech.user.common.exception.ConflictException;
import com.edutech.shared.domain.UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@UseCase
@RequiredArgsConstructor
public class BulkImportStudentsCommandHandler implements BulkImportStudentsUseCase {

    private final StudentRepository studentRepository;
    private final AuthUserLookupPort authUserLookupPort;
    private final UserEventPublisher userEventPublisher;

    @Override
    @Transactional
    public int importCsv(byte[] csvContent) {
        int imported = 0;
        try (var reader = new BufferedReader(new InputStreamReader(new ByteArrayInputStream(csvContent), StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 7) {
                    throw new BusinessException("Invalid CSV row: " + line);
                }
                UUID authUserId = UUID.fromString(parts[0].trim());
                if (!authUserLookupPort.userExists(authUserId)) {
                    throw new BusinessException("Auth user does not exist: " + authUserId);
                }
                StudentCode code = StudentCode.of(parts[2].trim());
                if (studentRepository.existsByStudentCode(code)) {
                    throw new ConflictException("Student code already exists: " + code.value());
                }
                Student student = new Student(
                        StudentId.generate(),
                        UserId.of(authUserId),
                        parts[1].trim(),
                        code,
                        parts[3].trim(),
                        parts[4].trim(),
                        Semester.valueOf(parts[5].trim()),
                        Integer.parseInt(parts[6].trim())
                );
                studentRepository.save(student);
                imported++;
            }
        } catch (BusinessException | ConflictException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessException("Failed to import CSV: " + ex.getMessage());
        }
        if (imported > 0) {
            userEventPublisher.publish(new StudentsBulkImportedEvent(
                    UUID.randomUUID(),
                    Instant.now(),
                    "bulk-import",
                    1,
                    imported
            ));
        }
        return imported;
    }
}
