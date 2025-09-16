package nl.alliander.assessment.incomingadapter.assessment.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.*;


@JsonIgnoreProperties(ignoreUnknown = true)
public record FindingDTO(
        @NotNull @Min(0)
        int findingId,
        @NotNull @Min(0)
        int normId,
        @NotBlank @JsonProperty("text") @Size(max = 500) @Pattern(regexp = "^[A-z-,:; ]+$", message = "input contains illegal characters")
        String text,
        @Min(0) @Max(100)
        int risk
) {

}
