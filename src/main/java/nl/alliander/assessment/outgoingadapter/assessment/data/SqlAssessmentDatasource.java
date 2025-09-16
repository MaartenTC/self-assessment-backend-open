package nl.alliander.assessment.outgoingadapter.assessment.data;

import nl.alliander.assessment.outgoingadapter.outgoingacl.data.AssessmentData;
import nl.alliander.assessment.outgoingadapter.outgoingacl.translator.EntityTranslator;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.business.service.exception.ApplicationNotFoundException;
import nl.alliander.assessment.business.service.exception.NoMeasurementsException;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.AssessmentEntity;
import nl.alliander.assessment.business.domain.Assessment;
import nl.alliander.assessment.business.domain.Measurement;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.global.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SqlAssessmentDatasource implements AssessmentData {
    private final AssessmentJpa assessmentJpa;
    private final EntityTranslator translator;

    private final Logger logger = LoggerFactory.getLogger(SqlAssessmentDatasource.class);

    public SqlAssessmentDatasource(AssessmentJpa assessmentRepo, EntityTranslator translator) {
        this.assessmentJpa = assessmentRepo;
        this.translator = translator;
    }

    @Override
    public Result<AssessmentNotFoundException, Assessment> findAssessmentByApplicationId(String id) {
        logger.info("\u001B[32mFinding assessment {}\u001B[0m", id);
        Optional<AssessmentEntity> assessment = assessmentJpa.findAssessmentEntityById(id);
        return Result.fromOptional(assessment.map(translator::assessmentEntityToAssessment), AssessmentNotFoundException::new);
    }

    @Override
    public void save(Assessment assessment) {
        logger.info("\u001B[32mSaving assessment {}\u001B[0m", assessment);
        assessmentJpa.save(translator.assessmentToEntity(assessment));
    }

    @Override
    public Result<AssessmentNotFoundException, Assessment> addMeasurements(String applicationId, List<Measurement> measurements) {
        logger.info("\u001B[32mUpdating assessment {}\u001B[0m", applicationId);
        Optional<AssessmentEntity> assessment = assessmentJpa.findAssessmentEntityById(applicationId);
        return Result.fromOptional(assessment, AssessmentNotFoundException::new).map(assessmentEntity -> {
            assessmentEntity.measurements.addAll(measurements.stream().map(translator::measurementToEntity).toList());
            assessmentEntity.lastModified = ZonedDateTime.now();
            assessmentJpa.save(assessmentEntity);
            return translator.assessmentEntityToAssessment(assessmentEntity);
        });
    }

    @Override
    public Result<AssessmentNotFoundException, List<Assessment>> getAssessments() {
        logger.info("\u001B[32mGetting all assessments\u001B[0m");
        List<AssessmentEntity> assessmentEntities = assessmentJpa.findAll();
        if (assessmentEntities.isEmpty()) {
            return new Err<>(new AssessmentNotFoundException());
        }
        return new Ok<>(assessmentEntities.stream().map(translator::assessmentEntityToAssessment).toList());
    }

    @Override
    public Result<AssessmentNotFoundException, Application> getApplicationFromAssessment(String id) {
        return Result.fromOptional(assessmentJpa.findAssessmentEntityById(id), AssessmentNotFoundException::new).map(assessmentEntity ->
                translator.applicationEntityToApplication(assessmentEntity.application));
    }


    @Override
    public Result<ApplicationNotFoundException, Application> updateApplicationContext(Application application) {
        /**
         * use the application id from the given application to get the associated assessment
         * update the application within the assessment and then return that application
         */
        Optional<AssessmentEntity> assessmentEntity = assessmentJpa.findAssessmentEntityById(application.applicationId());
        return Result.fromOptional(assessmentEntity, ApplicationNotFoundException::new).map(
                entity -> {
                    entity.application.type = application.type();
                    entity.application.lifecyclePhase = application.lifecyclePhase();
                    entity.application.systemSize = application.systemSize();
                    entity.application.language = application.language();
                    entity.application.deploymentType = application.deploymentType();
                    assessmentJpa.save(entity);
                    logger.info("\u001B[32mApplication with id {} updated\u001B[0m", application.applicationId());
                    return translator.applicationEntityToApplication(entity.application);
                }
        );
    }

    @Override
    public Result<NoMeasurementsException, Measurement> latestMeasurementByApplicationIdAndNormId(String applicationId, int normId) {
        return Result.fromOptional(assessmentJpa.findLatestMeasurementEntityByApplicationIdAndNormId(applicationId, normId), NoMeasurementsException::new)
                .map(translator::measurementEntityToMeasurement);

    }

}
