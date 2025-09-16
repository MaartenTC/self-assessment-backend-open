package nl.alliander.assessment.incomingadapter.norm.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NormsetDTO(
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-z-]+$", message = "input contains illegal characters")
        String name,
        @NotBlank @Size(max = 10) @Pattern(regexp = "^[A-z-.0-9]+$", message = "input contains illegal characters")
        String version,
        @Pattern(regexp = "^(https?:\\/\\/)?([\\da-z\\.-]+)\\.([a-z\\.]{2,6})([\\/\\w \\.-]*)\\/?$", message = "input contains illegal characters")
        String link,
        @NotEmpty
        List<NormDTO> norms) {

}
