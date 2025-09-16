package nl.alliander.assessment.business.service.exception;

public class ApplicationNotFoundException extends NotFoundException {
    public ApplicationNotFoundException() {
        super("Application not found");
    }
}
