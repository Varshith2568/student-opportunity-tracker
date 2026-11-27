package com.opportunitytracker.studentopportunitytracker.exception;

import org.springframework.http.HttpStatusCode;

/**
 * Represents an upstream Gemini AI integration or configuration failure.
 */
public class AIServiceException extends RuntimeException {

    private final HttpStatusCode status;

    public AIServiceException(HttpStatusCode status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatusCode getStatus() {
        return status;
    }
}
