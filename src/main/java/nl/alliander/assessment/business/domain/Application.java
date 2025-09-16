package nl.alliander.assessment.business.domain;

import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;

public record Application(
        String applicationId,
        String name,
        ApplicationType type,
        LifecyclePhase lifecyclePhase,
        int systemSize,
        ProgrammingLanguage language,
        DeploymentType deploymentType
) {
    public Application(String applicationId, String name) {
        this(applicationId, name, null, null, 0, null, null);
    }

}
