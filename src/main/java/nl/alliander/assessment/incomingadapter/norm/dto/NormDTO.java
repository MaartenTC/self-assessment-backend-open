package nl.alliander.assessment.incomingadapter.norm.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.micrometer.common.lang.Nullable;
import jakarta.validation.constraints.*;
import nl.alliander.assessment.incomingadapter.assessment.dto.FindingDTO;
import nl.alliander.assessment.global.enums.AssessmentType;

import java.time.ZonedDateTime;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NormDTO(
        @NotNull @Min(0)
        int normId,
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-z-]+$", message = "input contains illegal characters")
        String name,
        @NotBlank @Size(max = 500) @Pattern(regexp = "^[A-z,.:; \n]+$", message = "input contains illegal characters")
        String explanation,
        @Pattern(regexp = "^(https?:\\/\\/)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([\\/\\w \\.-]*)\\/?$", message = "input contains illegal characters")
        String link,
        List<String> categories,
        @NotNull
        AssessmentType assessmentType,
        @NotEmpty
        List<FindingDTO> findings,
        @Nullable @PastOrPresent
        ZonedDateTime lastModified
) {
}
