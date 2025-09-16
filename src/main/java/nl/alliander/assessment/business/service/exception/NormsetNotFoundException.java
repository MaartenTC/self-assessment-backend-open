package nl.alliander.assessment.business.service.exception;

public class NormsetNotFoundException extends NotFoundException {
    public NormsetNotFoundException() {
        super("normset not found");
    }
}
