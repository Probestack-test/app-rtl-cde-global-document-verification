package com.probestack.forgestudio.design.advice;

import com.probestack.forgestudio.design.exception.ApiError;
import com.probestack.forgestudio.design.exception.ApiException;
import com.probestack.forgestudio.design.validation.GeneratedValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;


/**
 * Centralized generated API exception mapper.
 *
 * <p>All handled errors use the same {@link ApiError} response shape. Stack
 * traces are disabled by default and should only be enabled for local debugging.</p>
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @Value("${app.exception.include-system-message:true}")
    private boolean includeSystemMessage;

    @Value("${app.exception.include-stacktrace:false}")
    private boolean includeStacktrace;

    @Value("${app.exception.include-correlation-id:true}")
    private boolean includeCorrelationId;

    /** Handles api exception and builds the error response. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApiException(ApiException exception, HttpServletRequest request) {
        return build(
                exception.getStatus(),
                exception.getCode(),
                exception.getUserMessage(),
                exception.getSystemMessage(),
                exception,
                request
        );
    }

    /** Handles generated validation and builds the error response. */
    @ExceptionHandler(GeneratedValidationException.class)
    public ResponseEntity<ApiError> handleGeneratedValidation(
            GeneratedValidationException exception,
            HttpServletRequest request
    ) {
        return build(
                HttpStatus.BAD_REQUEST,
                "validation_error",
                "Request validation failed",
                String.join("; ", exception.getErrors()),
                exception,
                request
        );
    }

    /** Handles bean validation and builds the error response. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBeanValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "validation_error", "Request validation failed",
                exception.getMessage(), exception, request);
    }

    /** Handles constraint violation and builds the error response. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiError> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "validation_error", "Request validation failed",
                exception.getMessage(), exception, request);
    }

    /** Handles type mismatch and builds the error response. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "invalid_request_parameter",
                "Invalid request parameter",
                "Invalid value for parameter '" + exception.getName() + "': " + exception.getMessage(),
                exception,
                request);
    }

    /** Handles missing parameter and builds the error response. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParameter(
            MissingServletRequestParameterException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "missing_request_parameter",
                "Missing request parameter",
                "Required parameter '" + exception.getParameterName() + "' is not present",
                exception,
                request);
    }

    /** Handles missing header and builds the error response. */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiError> handleMissingHeader(
            MissingRequestHeaderException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "missing_request_header",
                "Missing request header",
                "Required header '" + exception.getHeaderName() + "' is not present",
                exception,
                request);
    }

    /**
     * The caller asked for a format this endpoint cannot give (for example JSON from the Prometheus endpoint). That is the
     * caller's mistake, so it is a 406, not a server error. The answer is JSON whatever the caller asked for, because
     * the formats they asked for are the ones that could not be produced.
     *
     * @param exception the failure
     * @param request   the request
     * @return a 406 with the error body
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> handleNotAcceptable(
            HttpMediaTypeNotAcceptableException exception,
            HttpServletRequest request
    ) {
        ResponseEntity<ApiError> answer = build(HttpStatus.NOT_ACCEPTABLE, "not_acceptable",
                "The requested format is not available",
                "This endpoint can answer: " + exception.getSupportedMediaTypes(),
                exception, request);
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE).contentType(MediaType.APPLICATION_JSON).body(answer.getBody());
    }

    /** Handles unreadable body and builds the error response. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadableBody(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, "invalid_request_body",
                "Request body is invalid", exception.getMessage(), exception, request);
    }

    /** Handles not found and builds the error response. */
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(Exception exception, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ApiException.RESOURCE_NOT_FOUND,
                "Requested resource was not found", exception.getMessage(), exception, request);
    }

    /** Handles response status and builds the error response. */
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(
            ResponseStatusException exception,
            HttpServletRequest request
    ) {
        HttpStatus status = HttpStatus.valueOf(exception.getStatusCode().value());
        String code = status == HttpStatus.NOT_FOUND ? ApiException.RESOURCE_NOT_FOUND : "request_failed";
        String userMessage = status == HttpStatus.NOT_FOUND ? "Requested resource was not found" : "Request failed";
        return build(status, code, userMessage, exception.getReason(), exception, request);
    }

    // No handler here is specific to a persistence technology (e.g. Spring's DataAccessException,
    // from spring-tx) — this class is now generated unconditionally regardless of whether
    // persistence is enabled (PersistenceType.NONE is a valid, selectable choice), so it must not
    // depend on a dependency that choice might not bring onto the classpath. Persistence failures
    // still get a proper 500 via the generic handler below.

    /** Handles generic and builds the error response. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception exception, HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, ApiException.INTERNAL_ERROR,
                "Unexpected service error", exception.getMessage(), exception, request);
    }

    private ResponseEntity<ApiError> build(
            HttpStatus status,
            String code,
            String userMessage,
            String systemMessage,
            Exception exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                status.value(),
                code,
                userMessage,
                includeSystemMessage ? safe(systemMessage) : null,
                request.getRequestURI(),
                includeCorrelationId ? correlationId(request) : null
        );
        if (includeStacktrace) {
            error.setStackTrace(stacktrace(exception));
        }
        return ResponseEntity.status(status).body(error);
    }

    private String correlationId(HttpServletRequest request) {
        String fromMdc = MDC.get("correlationId");
        if (fromMdc != null && !fromMdc.isBlank()) {
            return safe(fromMdc);
        }
        String headerValue = request.getHeader("X-Correlation-ID");
        return headerValue == null || headerValue.isBlank() ? null : safe(headerValue);
    }

    private String stacktrace(Exception exception) {
        StringBuilder trace = new StringBuilder(exception.toString());
        for (StackTraceElement element : exception.getStackTrace()) {
            trace.append("\n\tat ").append(element);
        }
        return trace.toString();
    }

    private String safe(String value) {
        if (value == null || value.isBlank()) {
            return "-";
        }
        return value.replaceAll("[\\r\\n\\t]", "_");
    }
}
