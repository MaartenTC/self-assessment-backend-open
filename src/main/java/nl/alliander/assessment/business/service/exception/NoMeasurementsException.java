package nl.alliander.assessment.business.service.exception;

public class NoMeasurementsException extends NotFoundException {
    public NoMeasurementsException() {
        super("no measurements");
    }
}
