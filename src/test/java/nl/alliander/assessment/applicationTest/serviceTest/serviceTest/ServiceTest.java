package nl.alliander.assessment.applicationTest.serviceTest.serviceTest;


import nl.alliander.assessment.ObjectCreator;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.outgoingadapter.outgoingacl.data.AssessmentData;
import nl.alliander.assessment.business.domain.Norm;
import nl.alliander.assessment.business.service.exception.ApplicationNotFoundException;
import nl.alliander.assessment.business.service.exception.NoMeasurementsException;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.incomingadapter.incomingacl.data.NormData;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.business.domain.Assessment;
import nl.alliander.assessment.business.domain.Normset;
import nl.alliander.assessment.business.service.AssessmentService;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.business.service.exception.NormsetNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class ServiceTest {
    @MockitoBean
    private AssessmentData assessmentData;
    @MockitoBean
    private NormData normData;
    @Autowired
    private AssessmentService assessmentService;
    @Mock
    private Application applicationDTO;
    @Mock
    private Assessment assessment;
    @Mock
    private Assessment assessmentDTO;
    @Mock
    private Normset normset;
    @Mock
    private Norm norm;
    @Mock
    private Application application;


    @Test
    void startAssessment_NewAssessment_CreatedAndSaved() {
        when(applicationDTO.applicationId()).thenReturn("lorem");
        when(assessmentData.findAssessmentByApplicationId(any(String.class))).thenReturn(new Err<>(new AssessmentNotFoundException()));

        Assessment result = assessmentService.startAssessment(applicationDTO);

        verify(assessmentData).save(any(Assessment.class));
        assertNotNull(result);
    }

    @Test
    void startAssessment_ExistingAssessment_ReturnsDTO() {
        when(applicationDTO.applicationId()).thenReturn("lorem");
        when(assessmentData.findAssessmentByApplicationId(any(String.class))).thenReturn(new Ok<>(assessment));

        Assessment result = assessmentService.startAssessment(applicationDTO);

        assertNotNull(result);
    }

    @Test
    void getNormset_Success_ReturnsDTO() {
        Norm newNorm = ObjectCreator.createNorm();
        Normset newNormset = new Normset("testNormset", "1", "link", List.of(newNorm));
        when(normData.getNormset()).thenReturn(new Ok<>(newNormset));
        when(assessmentData.latestMeasurementByApplicationIdAndNormId(any(String.class), any(Integer.class))).thenReturn(new Err<>(new NoMeasurementsException()));
        Normset result = assessmentService.getNormset("id1");

        assertNotNull(result);
        assertEquals(newNormset, result);
    }

    @Test
    void getNormset_NotFound_ThrowsException() {
        when(normData.getNormset()).thenReturn(new Err<>(new NormsetNotFoundException()));
        assertThrows(NormsetNotFoundException.class, () -> assessmentService.getNormset("id1"));
    }

    @Test
    void updateAssessmentFail_throwsException() {
        when(assessmentData.updateApplicationContext(any(Application.class))).thenReturn(new Err<>(new ApplicationNotFoundException()));
        assertThrows(ApplicationNotFoundException.class, () -> assessmentService.updateApplicationContext(application));
    }

    @ParameterizedTest
    @MethodSource("generateMeasurements")
    void riskByNormsTest(Norm norm, Measurement measurement, int expectedRisk) {

        when(assessmentData.latestMeasurementByApplicationIdAndNormId(any(String.class), any(Integer.class))).thenReturn(new Ok<>(measurement));

        Map<Integer, Integer> map = assessmentService.getRiskByNorms("lorem", List.of(norm));
        assertEquals(expectedRisk, map.get(norm.normId()));
    }

    static Stream<Arguments> generateMeasurements() {
        Norm tempNorm = ObjectCreator.createNorm();
        Measurement normalMeasurement = new Measurement("Lorem",
                new Finding(1, tempNorm.normId(), "lorem", 20), ZonedDateTime.of(LocalDateTime.of(2025, 1, 2, 1, 1), ZoneId.of("Europe/Amsterdam")));
        Measurement correctedMeasurement = new Measurement("Lorem",
                new Finding(1, tempNorm.normId(), "lorem", 20), new Correction("comment", 30), ZonedDateTime.of(LocalDateTime.of(2025, 1, 1, 1, 1), ZoneId.of("Europe/Amsterdam")));

        return Stream.of(
                Arguments.of(tempNorm, normalMeasurement, normalMeasurement.finding().risk()),
                Arguments.of(tempNorm, correctedMeasurement, correctedMeasurement.correction().newRisk())
        );
    }


}

