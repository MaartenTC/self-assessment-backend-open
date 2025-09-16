package nl.alliander.assessment.incomingadapter.incomingacl.translator;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.alliander.assessment.incomingadapter.application.dto.ApplicationDTO;
import nl.alliander.assessment.incomingadapter.application.dto.GHubRepo;
import nl.alliander.assessment.incomingadapter.assessment.dto.AssessmentDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.CorrectionDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.MeasurementDTO;

import nl.alliander.assessment.incomingadapter.assessment.dto.FindingDTO;
import nl.alliander.assessment.incomingadapter.norm.dto.NormDTO;
import nl.alliander.assessment.incomingadapter.norm.dto.NormsetDTO;
import nl.alliander.assessment.global.Generated;
import nl.alliander.assessment.business.domain.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Arrays;
import java.util.List;

@Mapper(componentModel = "spring")
public interface DTOTranslator {
    @Generated
    @Mapping(target = "applicationId", source = "application.applicationId")
    @Mapping(target = "applicationName", source = "application.name")
    AssessmentDTO assessmentToDTO(Assessment assessment);

    @Generated
    List<AssessmentDTO> assessmentsToDTO(List<Assessment> assessments);

    @Generated
    NormsetDTO normsetToDTO(Normset dto);

    @Generated
    FindingDTO findingToDTO(Finding finding);

    @Generated
    CorrectionDTO correctionToDTO(Correction correction);

    @Generated
    default MeasurementDTO measurementToDTO(Measurement measurement) {
        return new MeasurementDTO(measurement.explanation(), findingToDTO(measurement.finding()), correctionToDTO(measurement.correction()), measurement.creationdate());
    }

    @Generated
    ApplicationDTO applicationToDTO(Application dto);

    @Generated
    List<ApplicationDTO> applicationsToDTO(List<Application> applications);

    @Generated
    Finding findingDTOToFinding(FindingDTO dto);

    @Generated
    List<Measurement> measurementsDTOToMeasurements(List<MeasurementDTO> measurements);

    @Generated
    Correction correctionDTOToCorrection(CorrectionDTO dto);

    default Measurement measurementDTOToMeasurement(MeasurementDTO dto) {
        if (dto.correction() != null) {
            return new Measurement(dto.explanation(), findingDTOToFinding(dto.finding()), correctionDTOToCorrection(dto.correction()), dto.creationDate());
        }
        return new Measurement(dto.explanation(), findingDTOToFinding(dto.finding()), dto.creationDate());

    }

    default List<Application> ghubResponseToApplications(String response) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        GHubRepo[] repos = mapper.readValue(response, GHubRepo[].class);
        return Arrays.stream(repos).map(repo -> new Application(repo.fullName(), String.valueOf(repo.id()))).toList();

    }

    default Normset normsetDtoToNormset(NormsetDTO dto) {
        return new Normset(dto.name(), dto.version(), dto.link(), dto.norms().stream().map(n -> normDTOToNorm(n)).toList());
    }

    default Norm normDTOToNorm(NormDTO dto) {
        return new Norm(dto.normId(), dto.name(), dto.explanation(), dto.link(), dto.categories(), dto.assessmentType(),
                dto.findings().stream().map(f -> new Finding(f.findingId(), f.normId(), f.text(), f.risk())).toList(), dto.lastModified());
    }

    default Application applicationDTOToApplication(ApplicationDTO dto) {
        return new Application(dto.applicationId(), dto.name(), dto.type(), dto.lifecyclePhase(), dto.systemSize(), dto.language(), dto.deploymentType());

    }
}
