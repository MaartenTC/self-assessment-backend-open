package nl.alliander.assessment.business.service.exception;

public class AssessmentNotFoundException extends NotFoundException {
    public AssessmentNotFoundException() {
        super("no assessment found");
    }
}
