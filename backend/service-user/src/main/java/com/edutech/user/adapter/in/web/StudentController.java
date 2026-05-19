package com.edutech.user.adapter.in.web;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.domain.pagination.PageRequest;
import com.edutech.shared.security.SecurityContextHelper;
import com.edutech.shared.security.annotation.RequireRole;
import com.edutech.user.adapter.in.web.request.UpdateStudentProfileRequest;
import com.edutech.user.adapter.in.web.response.BulkImportResponse;
import com.edutech.user.application.command.UpdateStudentProfileCommand;
import com.edutech.user.application.command.handler.UpdateStudentProfileCommandHandler;
import com.edutech.user.application.query.SearchStudentsQuery;
import com.edutech.user.application.query.handler.SearchStudentsQueryHandler;
import com.edutech.user.common.exception.UnauthorizedException;
import com.edutech.user.domain.port.in.BulkImportStudentsUseCase;
import com.edutech.user.domain.port.in.GetStudentProfileUseCase;
import com.edutech.user.domain.readmodel.StudentProfileResult;
import com.edutech.user.domain.readmodel.StudentSummaryResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/students")
@RequiredArgsConstructor
@Tag(name = "User Management")
public class StudentController {

    private final GetStudentProfileUseCase getStudentProfileUseCase;
    private final UpdateStudentProfileCommandHandler updateStudentProfileCommandHandler;
    private final SearchStudentsQueryHandler searchStudentsQueryHandler;
    private final BulkImportStudentsUseCase bulkImportStudentsUseCase;
    private final SecurityContextHelper securityContextHelper;

    @GetMapping("/{id}")
    @Operation(summary = "Get student profile by ID")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Profile found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Not found")
    })
    public ApiResponse<StudentProfileResult> getById(@PathVariable UUID id) {
        UUID requesterId = currentUserId();
        return ApiResponse.ok(getStudentProfileUseCase.getByStudentId(
                id,
                requesterId,
                isPrivileged()
        ));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current student profile")
    public ApiResponse<StudentProfileResult> me() {
        return ApiResponse.ok(getStudentProfileUseCase.getByAuthUserId(currentUserId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current student profile (phone, avatar only)")
    public ApiResponse<Void> updateMe(@Valid @RequestBody UpdateStudentProfileRequest request) {
        updateStudentProfileCommandHandler.handle(new UpdateStudentProfileCommand(
                currentUserId(),
                request.phone(),
                request.avatarUrl()
        ));
        return ApiResponse.ok(null);
    }

    @GetMapping
    @RequireRole({"LECTURER", "ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Search students with pagination")
    public ApiResponse<List<StudentSummaryResult>> search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String faculty,
            @RequestParam(required = false) Double minGpa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        var result = searchStudentsQueryHandler.search(new SearchStudentsQuery(
                name, code, major, faculty, minGpa, PageRequest.of(page, size)
        ));
        return ApiResponse.paginated(result.content(), result, page, size);
    }

    @PostMapping(value = "/bulk-import", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @RequireRole({"ADMIN", "SUPER_ADMIN"})
    @Operation(summary = "Bulk import students from CSV (ADMIN only)")
    public ApiResponse<BulkImportResponse> bulkImport(@RequestParam("file") MultipartFile file) throws IOException {
        int count = bulkImportStudentsUseCase.importCsv(file.getBytes());
        return ApiResponse.ok(new BulkImportResponse(count));
    }

    private UUID currentUserId() {
        return securityContextHelper.getCurrentUserId()
                .orElseThrow(() -> new UnauthorizedException("Not authenticated"));
    }

    private boolean isPrivileged() {
        return securityContextHelper.hasRole("LECTURER")
                || securityContextHelper.hasRole("ADMIN")
                || securityContextHelper.hasRole("SUPER_ADMIN");
    }
}
