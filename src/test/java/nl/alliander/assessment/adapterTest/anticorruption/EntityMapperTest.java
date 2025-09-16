package nl.alliander.assessment.adapterTest.anticorruption;

import nl.alliander.assessment.outgoingadapter.outgoingacl.translator.EntityTranslator;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.ZonedDateTime;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class EntityMapperTest {
    private EntityTranslator translator;
    private Application application;
    private ApplicationEntity applicationEntity;

    @BeforeEach
    void setup() {
        translator = Mappers.getMapper(EntityTranslator.class);
        this.application = new Application("id2009", "Minecraft",
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null);
        this.applicationEntity = new ApplicationEntity("id2009", "Minecraft",
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null);
    }

    @Test
    void testApplicationEntityToApplication() {
        Application applicationFound = translator.applicationEntityToApplication(applicationEntity);

        assertThat(applicationFound.applicationId()).isEqualTo(applicationEntity.applicationId);
        assertThat(applicationFound.name()).isEqualTo(applicationEntity.name);
        assertThat(applicationFound.type()).isEqualTo(applicationEntity.type);
    }

    @Test
    void testNullApplicationToEntity() {
        assertThrows(NullPointerException.class, () -> translator.applicationEntityToApplication(null));
    }

    @Test
    void testAssessmentEntityToAssessment() {
        MeasurementEntity m1 = new MeasurementEntity("meting gedaan", new FindingEntity(1, "text", 100, 2), ZonedDateTime.now());
        AssessmentEntity entity = new AssessmentEntity(
                applicationEntity,
                ZonedDateTime.now(),
                ZonedDateTime.now(),
                List.of(m1)
        );

        Assessment assessment = translator.assessmentEntityToAssessment(entity);

        assertThat(assessment.application().applicationId()).isEqualTo(entity.application.applicationId);
        assertEquals(1, assessment.measurements().size());
    }

    @Test
    void testAssessmentToEntity() {

        Measurement m1 = new Measurement("meting gedaan", new Finding(1, 2, "lorem", 20), ZonedDateTime.now());
        ZonedDateTime now = ZonedDateTime.now();
        Assessment assessment = new Assessment(
                now,
                now,
                application,
                List.of(m1)
        );

        AssessmentEntity entity = translator.assessmentToEntity(assessment);
        assertThat(entity).isNotNull();

        assertEquals(entity.creationDate, assessment.creationDate());
        assertEquals(1, entity.measurements.size());
    }

    @Test
    void measurementEntityToMeasurementTestWithCorrection() {
        MeasurementEntity measurementEntity = new MeasurementEntity("meting gedaan", new FindingEntity(1, "text", 100, 2), new CorrectionEntity("hee hoo peanuts", 80), ZonedDateTime.now());
        Measurement expectedMeasurement = new Measurement("meting gedaan", new Finding(1, 2, "text", 100), new Correction("hee hoo peanuts", 80), ZonedDateTime.now());

        Measurement actualMeasurement = translator.measurementEntityToMeasurement(measurementEntity);
        assertEquals(expectedMeasurement.correction().correctionComment(), actualMeasurement.correction().correctionComment());
        assertEquals(expectedMeasurement.correction().newRisk(), actualMeasurement.correction().newRisk());
    }

    @Test
    void measurementToEntityWithCorrection() {
        Measurement measurement = new Measurement("meting gedaan", new Finding(1, 2, "text", 100), new Correction("hee hoo peanuts", 80), ZonedDateTime.now());
        MeasurementEntity expectedMeasurementEntity = new MeasurementEntity("meting gedaan", new FindingEntity(1, "text", 100, 2), new CorrectionEntity("hee hoo peanuts", 80), ZonedDateTime.now());

        MeasurementEntity actualMeasurementEntity = translator.measurementToEntity(measurement);
        assertEquals(expectedMeasurementEntity.correction.correctionComment, actualMeasurementEntity.correction.correctionComment);
        assertEquals(expectedMeasurementEntity.correction.newRisk, actualMeasurementEntity.correction.newRisk);
    }

    @Test
    void measurementEntityToMeasurementTestWithoutCorrection() {
        MeasurementEntity measurementEntity = new MeasurementEntity("meting gedaan", new FindingEntity(1, "text", 100, 2), ZonedDateTime.now());
        Measurement expectedMeasurement = new Measurement("meting gedaan", new Finding(1, 2, "text", 100), ZonedDateTime.now());

        Measurement actualMeasurement = translator.measurementEntityToMeasurement(measurementEntity);
        assertEquals(expectedMeasurement.explanation(), actualMeasurement.explanation());
    }

    @Test
    void measurementToEntityWithoutCorrection() {
        Measurement measurement = new Measurement("meting gedaan", new Finding(1, 2, "text", 100), ZonedDateTime.now());
        MeasurementEntity expectedMeasurementEntity = new MeasurementEntity("meting gedaan", new FindingEntity(1, "text", 100, 2), ZonedDateTime.now());

        MeasurementEntity actualMeasurementEntity = translator.measurementToEntity(measurement);
        assertEquals(expectedMeasurementEntity.explanation, actualMeasurementEntity.explanation);
    }
}
