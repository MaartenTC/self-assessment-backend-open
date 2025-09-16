package nl.alliander.assessment;

import nl.alliander.assessment.business.domain.Finding;
import nl.alliander.assessment.business.domain.Measurement;
import nl.alliander.assessment.business.domain.Norm;
import nl.alliander.assessment.global.enums.AssessmentType;

import java.time.ZonedDateTime;
import java.util.List;

public class ObjectCreator {
    public static Norm createNorm() {
        return new Norm(2, "lorem", "lorem", "lorem", List.of("lorem"),
                AssessmentType.HEAVY, List.of(new Finding(1, 2, "lorem", 100)), null);
    }

    public static Norm createNorm(ZonedDateTime lastModified) {
        return new Norm(2, "lorem", "lorem", "lorem", List.of("lorem"),
                AssessmentType.HEAVY, List.of(new Finding(1, 2, "lorem", 100)), lastModified);
    }


    public Measurement createMeasurement() {
        return null;
    }

}
