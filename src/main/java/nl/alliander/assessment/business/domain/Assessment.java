package nl.alliander.assessment.business.domain;


import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;


public record Assessment(
        ZonedDateTime creationDate,
        ZonedDateTime lastModified,
        Application application,
        List<Measurement> measurements
) {
    public Assessment(ZonedDateTime creationDate, ZonedDateTime lastModified, Application application) {
        this(creationDate, lastModified, application, new ArrayList<>());
    }

}
