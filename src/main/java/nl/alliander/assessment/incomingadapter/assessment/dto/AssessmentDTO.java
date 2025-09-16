package nl.alliander.assessment.incomingadapter.assessment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micrometer.common.lang.Nullable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.ZonedDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AssessmentDTO(
        @NotBlank @Size(max = 36) @Pattern(regexp = "^[A-z0-9-]+$", message = "input contains illegal characters")
        String applicationId,
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-z- ]+$", message = "input contains illegal characters")
        String applicationName,
        @Past
        ZonedDateTime lastModified,
        @Nullable
        List<MeasurementDTO> measurements) {
}