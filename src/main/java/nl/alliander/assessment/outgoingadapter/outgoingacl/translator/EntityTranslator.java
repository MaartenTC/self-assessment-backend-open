package nl.alliander.assessment.outgoingadapter.outgoingacl.translator;

import nl.alliander.assessment.global.Generated;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.*;
import org.mapstruct.Mapper;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface EntityTranslator {

    default Measurement measurementEntityToMeasurement(MeasurementEntity entity) {
        if (entity.correction != null) {
            return new Measurement(entity.explanation, findingEntityToFinding(entity.finding), correctionEntityToCorrection(entity.correction), entity.creationDate);
        }
        return new Measurement(entity.explanation, findingEntityToFinding(entity.finding), entity.creationDate);
    }

    default MeasurementEntity measurementToEntity(Measurement measurement) {
        if (measurement.correction() != null) {
            return new MeasurementEntity(measurement.explanation(), findingToEntity(measurement.finding()), correctionToEntity(measurement.correction()), measurement.creationdate());
        }
        return new MeasurementEntity(measurement.explanation(), findingToEntity(measurement.finding()), measurement.creationdate());
    }

    default Assessment assessmentEntityToAssessment(AssessmentEntity entity) {
        return new Assessment(entity.creationDate, entity.lastModified, applicationEntityToApplication(entity.application),
                entity.measurements.stream().map(this::measurementEntityToMeasurement).collect(Collectors.toList())); // de list moet mutable zijn om metingen aan toe te kunnen voegen
    }

    default AssessmentEntity assessmentToEntity(Assessment assessment) {
        List<MeasurementEntity> measurements = new ArrayList<>();
        if (!assessment.measurements().isEmpty()) {
            measurements = assessment.measurements().stream().map(this::measurementToEntity).toList();
        }
        return new AssessmentEntity(
                applicationToEntity(assessment.application()),
                assessment.lastModified(),
                assessment.creationDate(),
                measurements
        );
    }

    default Application applicationEntityToApplication(ApplicationEntity entity) {
        return new Application(
                entity.applicationId,
                entity.name,
                entity.type,
                entity.lifecyclePhase,
                entity.systemSize,
                entity.language,
                entity.deploymentType
        );
    }

    default FindingEntity findingToEntity(Finding finding) {
        return new FindingEntity(finding.findingId(), finding.text(), finding.risk(), finding.normId());
    }

    default Finding findingEntityToFinding(FindingEntity entity) {
        return new Finding(entity.findingId, entity.normId, entity.text, entity.risk);
    }

    @Generated
    ApplicationEntity applicationToEntity(Application application);


    @Generated
    CorrectionEntity correctionToEntity(Correction correction);

    @Generated
    Correction correctionEntityToCorrection(CorrectionEntity entity);

}
