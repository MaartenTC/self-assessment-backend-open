package nl.alliander.assessment.incomingadapter.assessment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.ZonedDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MeasurementDTO(
        @JsonProperty("explanation") @Size(max = 500) @Nullable @Pattern(regexp = "^[A-z-,.;: ]+$", message = "input contains illegal characters")
        String explanation,
        @JsonProperty("finding") @NotNull
        FindingDTO finding,
        @Nullable
        CorrectionDTO correction,
        @NotNull @PastOrPresent
        ZonedDateTime creationDate
) {
}
