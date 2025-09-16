package nl.alliander.assessment.business.domain;

import java.time.ZonedDateTime;

public record Measurement(
        String explanation,
        Finding finding,
        Correction correction,
        ZonedDateTime creationdate
) {

    public Measurement(String explanation, Finding finding, ZonedDateTime creationdate) {
        this(explanation, finding, null, creationdate);
    }

}
