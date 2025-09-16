package nl.alliander.assessment.incomingadapter.assessment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record UpdateDTO(@NotBlank String applicationId, @NotEmpty List<MeasurementDTO> measurements) {
}
