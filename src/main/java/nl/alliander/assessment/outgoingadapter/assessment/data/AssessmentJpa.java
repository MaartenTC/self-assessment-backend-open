package nl.alliander.assessment.outgoingadapter.assessment.data;

import nl.alliander.assessment.outgoingadapter.assessment.data.entities.AssessmentEntity;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.MeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface AssessmentJpa extends JpaRepository<AssessmentEntity, Long> {
    Optional<AssessmentEntity> findAssessmentEntityById(String applicationId);

    @Query("SELECT m FROM AssessmentEntity a JOIN a.measurements m WHERE a.id = :applicationId AND m.finding.normId = :normId ORDER BY m.creationDate DESC LIMIT 1")
    Optional<MeasurementEntity> findLatestMeasurementEntityByApplicationIdAndNormId(String applicationId, int normId);
}
