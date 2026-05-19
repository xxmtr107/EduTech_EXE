package com.edutech.auth.common.exception;

import com.edutech.shared.api.ApiResponse;
import com.edutech.shared.api.ErrorCodes;
import com.edutech.shared.api.ErrorDetail;
import com.edutech.shared.api.ErrorResponse;
import com.edutech.shared.observability.TraceContext;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
        return build(ErrorCodes.INVALID_INPUT, ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(UnauthorizedException ex) {
        return build(ErrorCodes.UNAUTHORIZED, ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiResponse<Void>> handleForbidden(ForbiddenException ex) {
        return build(ErrorCodes.FORBIDDEN, ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(NotFoundException ex) {
        return build(ErrorCodes.NOT_FOUND, ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(ConflictException ex) {
        return build(ErrorCodes.CONFLICT, ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
    public ResponseEntity<ApiResponse<Void>> handleValidation(Exception ex) {
        List<ErrorDetail> details = List.of();
        if (ex instanceof MethodArgumentNotValidException validationException) {
            details = validationException.getBindingResult().getFieldErrors().stream()
                    .map(this::toDetail)
                    .toList();
        }
        ErrorResponse error = ErrorResponse.of(
                ErrorCodes.VALIDATION_FAILED,
                "Validation failed",
                details,
                TraceContext.getTraceId()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(IllegalArgumentException ex) {
        return build(ErrorCodes.VALIDATION_FAILED, ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex) {
        return build(ErrorCodes.INTERNAL_ERROR, "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ResponseEntity<ApiResponse<Void>> build(String code, String message, HttpStatus status) {
        ErrorResponse error = ErrorResponse.of(code, message, List.of(), TraceContext.getTraceId());
        return ResponseEntity.status(status).body(ApiResponse.error(error));
    }

    private ErrorDetail toDetail(FieldError fieldError) {
        return new ErrorDetail(fieldError.getField(), ErrorCodes.VALIDATION_FAILED, fieldError.getDefaultMessage());
    }
}
