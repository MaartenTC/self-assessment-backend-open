package nl.alliander.assessment.incomingadapter.application.security.exceptions;

public enum ExceptionReason {
    NOT_MODIFIED("Not Modified, no new request needed"),
    NOT_AUTHENTICATED("Requires authentication"),
    FORBIDDEN("Forbidden"),
    VALIDATION_FAILED_OR_ENDPOINT_SPAMMED("Validation failed, or endpoint has been spammed"),
    UNKNOWN("Unknown"),
    REQUEST_FAILED("Could not make request"),
    INTERRUPTED("Thread was interrupted or user input took too long"),
    INVALID_RESPONSE("Response did not match expected format");
    private final String explanation;

    ExceptionReason(String explanation) {
        this.explanation = explanation;
    }

    public String getExplanation() {
        return explanation;
    }
}
