package nl.alliander.assessment.incomingadapter.assessment.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CorrectionDTO(
        @NotBlank @Size(max = 500)
        String correctionComment,
        @Min(0) @Max(100)
        int newRisk) {
}
