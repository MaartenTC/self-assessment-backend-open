package nl.alliander.assessment.incomingadapter.application.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GHubRepo(
        @NotBlank @JsonProperty("full_name") @Size(max = 50) @Pattern(regexp = "[A-z- ]", message = "input contains illegal characters")
        String fullName,
        @Min(0) @JsonProperty("id")
        int id) {
}


