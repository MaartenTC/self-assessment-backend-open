package nl.alliander.assessment.adapterTest.dataTest;

import jakarta.transaction.Transactional;
import nl.alliander.assessment.business.service.exception.NoMeasurementsException;
import nl.alliander.assessment.incomingadapter.incomingacl.data.NormData;
import nl.alliander.assessment.global.Result;
import nl.alliander.assessment.outgoingadapter.outgoingacl.data.AssessmentData;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AssessmentDataTest {
    @Autowired
    AssessmentData assessmentData;
    @Autowired
    NormData normData;

    Application application = new Application("id99", "Application1",
            ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, DeploymentType.CLOUD);
    Application application2 = new Application("id98", "Application2",
            ApplicationType.FULL_STACK, LifecyclePhase.LEGACY, 20, ProgrammingLanguage.GO, DeploymentType.ON_PREMISE);
    Assessment assessment = new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), application);
    Assessment assessment2 = new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), application2);

    @BeforeEach
    void setUp() {
        assessmentData.save(assessment);
        assessmentData.save(assessment2);
    }

    @Test
    void savingAssessment() {
        Assessment newAssessment = new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), new Application("id2009", "Minecraft",
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null));
        assertAll(() -> assessmentData.save(newAssessment));
    }

    @Test
    void getAssessmentsTest() {
        Result<AssessmentNotFoundException, List<Assessment>> assessments = assessmentData.getAssessments();
        assertTrue(assessments.isOk());
    }

    @Test
    void testGettingLatestMeasurement() {
        Normset normset = normData.getNormset().recover(err -> {
            throw err;
        });
        Norm norm = normset.norms().getFirst();


        Measurement latestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.of(LocalDateTime.of(2025, 1, 2, 1, 1), ZoneId.of("Europe/Amsterdam")));
        Measurement oldestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.of(LocalDateTime.of(2025, 1, 1, 1, 1), ZoneId.of("Europe/Amsterdam")));
        assessmentData.addMeasurements(application.applicationId(), List.of(latestMeasurement, oldestMeasurement));

        Measurement foundMeasurement = assessmentData.latestMeasurementByApplicationIdAndNormId(application.applicationId(), norm.normId())
                .recover(err -> {
                    throw err;
                });
        assertEquals(latestMeasurement, foundMeasurement);
    }

    @Test
    void testGettingLatestMeasurementOnSameDate() {
        Normset normset = normData.getNormset().recover(err -> {
            throw err;
        });
        Norm norm = normset.norms().getFirst();


        Measurement oldestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.now());
        Measurement latestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.now());
        assessmentData.addMeasurements(application.applicationId(), List.of(oldestMeasurement));
        assessmentData.addMeasurements(application.applicationId(), List.of(latestMeasurement));

        Measurement foundMeasurement = assessmentData.latestMeasurementByApplicationIdAndNormId(application.applicationId(), norm.normId())
                .recover(err -> {
                    throw err;
                });
        assertEquals(latestMeasurement, foundMeasurement);
    }

    @Test
    void latestMeasurementsOnlyShowsMeasurementsForCurrentAssessment() {
        Normset normset = normData.getNormset().recover(err -> {
            throw err;
        });
        Norm norm = normset.norms().getFirst();


        Measurement latestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.of(LocalDateTime.of(2025, 1, 2, 1, 1), ZoneId.of("Europe/Amsterdam")));
        Measurement oldestMeasurement = new Measurement("Lorem",
                new Finding(1, norm.normId(), "lorem", 20), ZonedDateTime.of(LocalDateTime.of(2025, 1, 1, 1, 1), ZoneId.of("Europe/Amsterdam")));
        assessmentData.addMeasurements(application.applicationId(), List.of(latestMeasurement, oldestMeasurement));

        Measurement foundMeasurement = assessmentData.latestMeasurementByApplicationIdAndNormId(application.applicationId(), norm.normId())
                .recover(err -> {
                    throw err;
                });
        assertEquals(latestMeasurement, foundMeasurement);

        assertThrows(NoMeasurementsException.class, () -> assessmentData.latestMeasurementByApplicationIdAndNormId(application2.applicationId(), norm.normId())
                .recover(err -> {
                    throw err;
                }));
    }


}
