package nl.alliander.assessment.applicationTest.serviceTest.serviceTest;

import nl.alliander.assessment.outgoingadapter.assessment.data.AssessmentJpa;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.ApplicationEntity;
import nl.alliander.assessment.outgoingadapter.assessment.data.entities.AssessmentEntity;
import nl.alliander.assessment.business.domain.Finding;
import nl.alliander.assessment.business.domain.Measurement;
import nl.alliander.assessment.business.service.AssessmentService;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
class UpdateTest {
    @Autowired
    private AssessmentService assessmentService;
    @MockitoBean
    private AssessmentJpa assessmentJpa;

    @Mock
    private List<Measurement> measurementList;

    @Test
    void updateAssessment_found_SavesAssessment() {
        List<Measurement> measurements = List.of(new Measurement("Lorem", new Finding(1, 2, "Lorem", 10), ZonedDateTime.now()));
        AssessmentEntity assessment = new AssessmentEntity(new ApplicationEntity("id2009", "Minecraft",
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null), ZonedDateTime.now(), ZonedDateTime.now(), new ArrayList<>());
        when(assessmentJpa.findAssessmentEntityById(any(String.class))).thenReturn(Optional.of(assessment));
        assessmentService.updateAssessment("lorem", measurements);
        verify(assessmentJpa).save(assessment);
    }

    @Test
    void updateAssessment_notFound_throwsError() {
        when(assessmentJpa.findAssessmentEntityById(any(String.class))).thenReturn(Optional.empty());
        assertThrows(AssessmentNotFoundException.class, () -> assessmentService.updateAssessment("lorem", measurementList));

    }
}
