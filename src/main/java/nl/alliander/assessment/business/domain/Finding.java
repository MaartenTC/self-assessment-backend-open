package nl.alliander.assessment.business.domain;


public record Finding(
        int findingId,
        int normId,
        String text,
        int risk
) {
}
