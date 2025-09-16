package nl.alliander.assessment.business.domain;

import java.util.List;

public record Normset(
        String name,
        String version,
        String link,
        List<Norm> norms
) {

}
