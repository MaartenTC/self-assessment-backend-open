package nl.alliander.assessment.incomingadapter.application.security.exceptions;

public class RequestFailedException extends RuntimeException {
    private final ExceptionReason reason;

    public RequestFailedException(ExceptionReason reason) {
        super(reason.toString());
        this.reason = reason;
    }

    public ExceptionReason getReason() {
        return reason;
    }
}
