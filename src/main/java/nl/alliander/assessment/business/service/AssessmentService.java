package nl.alliander.assessment.business.service;

import jakarta.transaction.Transactional;
import nl.alliander.assessment.incomingadapter.incomingacl.data.ApplicationData;
import nl.alliander.assessment.incomingadapter.incomingacl.data.NormData;
import nl.alliander.assessment.outgoingadapter.outgoingacl.data.AssessmentData;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.business.service.exception.ApplicationNotFoundException;
import nl.alliander.assessment.global.Result;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Component
@Transactional
public class AssessmentService {

    private final AssessmentData assessmentData;
    private final ApplicationData applicationData;
    private final NormData normData;

    public AssessmentService(AssessmentData assessmentData, NormData normData, ApplicationData applicationData) {
        this.assessmentData = assessmentData;
        this.normData = normData;
        this.applicationData = applicationData;
    }

    public Assessment startAssessment(Application application) {
        /**
         * check if the application already has an assessment, create one if not.
         */
        Result<AssessmentNotFoundException, Assessment> result = assessmentData.findAssessmentByApplicationId(application.applicationId());
        return result.recover(err -> {
            Assessment newAssessment = new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), application);
            assessmentData.save(newAssessment);
            return newAssessment;
        });
    }

    public Normset getNormset(String applicationId) {
        /**
         * if measurements have been made, get the latest measurement per norm and add it to the norm.
         */
        return normData.getNormset().map(normset -> {
            List<Norm> normsWithLastModified = normset.norms().stream().map(norm ->
                    new Norm(
                            norm.normId(),
                            norm.name(),
                            norm.explanation(),
                            norm.link(),
                            norm.categories(),
                            norm.assessmentType(),
                            norm.findings(),
                            assessmentData.latestMeasurementByApplicationIdAndNormId(applicationId, norm.normId())
                                    .map(Measurement::creationdate)
                                    .recover(err -> null)
                    )
            ).toList();
            return new Normset(normset.name(), normset.version(), normset.link(), normsWithLastModified);
        }).recover(err -> {
            throw err;
        });
    }


    public void updateAssessment(String applicationId, List<Measurement> measurements) {
        /**
         * add completed measurements to assessment
         */
        assessmentData.addMeasurements(applicationId, measurements).recover(err -> {
            throw err;
        });
    }

    public List<Application> getApplications() {
        Result<RequestFailedException, List<Application>> result = applicationData.getApplications();
        return result.recover(err -> {
            throw err;
        });
    }

    public Application getApplicationById(String applicationId) {

        Result<AssessmentNotFoundException, Assessment> result = assessmentData.findAssessmentByApplicationId(applicationId);
        Result<AssessmentNotFoundException, Application> mappedResult = result.map(Assessment::application);
        return mappedResult.recover(err -> {
            throw err;
        });
    }

    public List<Assessment> getAssessments() {
        Result<AssessmentNotFoundException, List<Assessment>> result = assessmentData.getAssessments();
        return result.recover(err -> {
            throw err;
        });
    }

    public Assessment getAssessmentByApplicationId(String applicationId) {
        Result<AssessmentNotFoundException, Assessment> result = assessmentData.findAssessmentByApplicationId(applicationId);
        return result.recover(err -> {
            throw err;
        });
    }

    public Application updateApplicationContext(Application application) {
        Result<ApplicationNotFoundException, Application> result = assessmentData.updateApplicationContext(application);
        return result.recover(err -> {
            throw err;
        });
    }

    public Measurement getLatestMeasurement(String applicationId, int normId) {
        return assessmentData.latestMeasurementByApplicationIdAndNormId(applicationId, normId)
                .recover(err -> {
                    throw err;
                });
    }

    public Map<Integer, Integer> getRiskByNorms(String applicationId, List<Norm> norms) {
        Map<Integer, Integer> riskByNorm = new HashMap<>();
        norms.forEach(norm -> {
            Integer latestRisk = assessmentData.latestMeasurementByApplicationIdAndNormId(applicationId, norm.normId()).map(this::getLatestRisk)
                    .recover(err -> null);// null waardes worden hier geaccepteerd in de frontend
            riskByNorm.put(norm.normId(), latestRisk);
        });
        return riskByNorm;
    }

    private int getLatestRisk(Measurement measurement) {
        if (measurement.correction() != null) {
            return measurement.correction().newRisk();
        }
        return measurement.finding().risk();
    }

}

