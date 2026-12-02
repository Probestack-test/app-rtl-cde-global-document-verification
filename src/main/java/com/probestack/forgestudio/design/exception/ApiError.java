package com.probestack.forgestudio.design.exception;

import java.time.Instant;

/**
 * Standard error response returned by generated APIs when exception handling is selected.
 */
public class ApiError {

    private Instant timestamp = Instant.now();
    private int status;
    private String code;
    private String userMessage;
    private String systemMessage;
    private String path;
    private String correlationId;
    private String stackTrace;

    /** Creates the api error. */
    public ApiError() {
    }

    /** Creates the api error. */
    public ApiError(
            int status,
            String code,
            String userMessage,
            String systemMessage,
            String path,
            String correlationId
    ) {
        this.status = status;
        this.code = code;
        this.userMessage = userMessage;
        this.systemMessage = systemMessage;
        this.path = path;
        this.correlationId = correlationId;
    }

    /** Returns the timestamp. */
    public Instant getTimestamp() {
        return timestamp;
    }

    /** Sets the timestamp. */
    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    /** Returns the status. */
    public int getStatus() {
        return status;
    }

    /** Sets the status. */
    public void setStatus(int status) {
        this.status = status;
    }

    /** Returns the code. */
    public String getCode() {
        return code;
    }

    /** Sets the code. */
    public void setCode(String code) {
        this.code = code;
    }

    /** Returns the user message. */
    public String getUserMessage() {
        return userMessage;
    }

    /** Sets the user message. */
    public void setUserMessage(String userMessage) {
        this.userMessage = userMessage;
    }

    /** Returns the system message. */
    public String getSystemMessage() {
        return systemMessage;
    }

    /** Sets the system message. */
    public void setSystemMessage(String systemMessage) {
        this.systemMessage = systemMessage;
    }

    /** Returns the path. */
    public String getPath() {
        return path;
    }

    /** Sets the path. */
    public void setPath(String path) {
        this.path = path;
    }

    /** Returns the correlation id. */
    public String getCorrelationId() {
        return correlationId;
    }

    /** Sets the correlation id. */
    public void setCorrelationId(String correlationId) {
        this.correlationId = correlationId;
    }

    /** Returns the stack trace. */
    public String getStackTrace() {
        return stackTrace;
    }

    /** Sets the stack trace. */
    public void setStackTrace(String stackTrace) {
        this.stackTrace = stackTrace;
    }
}
