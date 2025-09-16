package nl.alliander.assessment.business.domain;

import nl.alliander.assessment.global.enums.AssessmentType;

import java.time.ZonedDateTime;
import java.util.List;


public record Norm(
        int normId,
        String name,
        String explanation,
        String link,
        List<String> categories,
        AssessmentType assessmentType,
        List<Finding> findings,
        ZonedDateTime lastModified
) {
}
