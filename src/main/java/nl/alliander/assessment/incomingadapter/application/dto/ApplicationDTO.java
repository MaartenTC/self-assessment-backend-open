package nl.alliander.assessment.incomingadapter.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micrometer.common.lang.Nullable;
import jakarta.validation.constraints.*;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ApplicationDTO(
        @NotBlank @Size(max = 36) @Pattern(regexp = "^[A-z0-9-]+$", message = "input contains illegal characters")
        String applicationId,
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-z0-9- ]+$", message = "input contains illegal characters")
        String name,
        @Nullable
        ApplicationType type,
        @Nullable
        LifecyclePhase lifecyclePhase,
        @Nullable @Min(0)
        int systemSize,
        @Nullable
        ProgrammingLanguage language,
        @Nullable
        DeploymentType deploymentType) {
}
