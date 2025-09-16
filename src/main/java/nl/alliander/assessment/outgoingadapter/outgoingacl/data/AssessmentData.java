package nl.alliander.assessment.outgoingadapter.outgoingacl.data;

import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.business.domain.Assessment;
import nl.alliander.assessment.business.domain.Measurement;
import nl.alliander.assessment.business.service.exception.ApplicationNotFoundException;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.business.service.exception.NoMeasurementsException;
import nl.alliander.assessment.global.Result;

import java.util.List;


public interface AssessmentData {

    Result<AssessmentNotFoundException, Assessment> findAssessmentByApplicationId(String applicationId);

    void save(Assessment assessment);

    Result<AssessmentNotFoundException, Assessment> addMeasurements(String applicationId, List<Measurement> measurements);

    Result<AssessmentNotFoundException, List<Assessment>> getAssessments();

    Result<AssessmentNotFoundException, Application> getApplicationFromAssessment(String id);

    Result<ApplicationNotFoundException, Application> updateApplicationContext(Application application);

    Result<NoMeasurementsException, Measurement> latestMeasurementByApplicationIdAndNormId(String applicationId, int normId);
}
