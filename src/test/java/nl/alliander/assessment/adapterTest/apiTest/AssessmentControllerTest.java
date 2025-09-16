package nl.alliander.assessment.adapterTest.apiTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import nl.alliander.assessment.incomingadapter.assessment.api.AssessmentController;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.application.dto.ApplicationDTO;

import nl.alliander.assessment.incomingadapter.assessment.dto.FindingDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.MeasurementDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.UpdateDTO;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.business.domain.*;

import nl.alliander.assessment.business.service.AssessmentService;
import nl.alliander.assessment.business.service.exception.NotFoundException;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AssessmentControllerTest {
    @MockitoBean
    private AssessmentService assessmentService;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper jacksonObjectMapper;
    @Autowired
    private AssessmentController controller;
    @Mock
    private Normset normset;
    @Mock
    private Application application;
    @Mock
    private FindingDTO findingDTO;
    @MockitoBean
    private DTOTranslator translator;
    @Mock
    private UpdateDTO updateDTO;

    static Stream<Arguments> provideExceptions() {
        return Stream.of(
                Arguments.of(new NotFoundException("Lorem"), HttpStatus.NOT_FOUND),
                Arguments.of(new Exception(), HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    static Stream<Arguments> provideRequestfailedExceptions() {
        return Stream.of(
                Arguments.of(new RequestFailedException(ExceptionReason.FORBIDDEN), HttpStatus.FORBIDDEN),
                Arguments.of(new RequestFailedException(ExceptionReason.NOT_MODIFIED), HttpStatus.NOT_MODIFIED),
                Arguments.of(new RequestFailedException(ExceptionReason.NOT_AUTHENTICATED), HttpStatus.UNAUTHORIZED),
                Arguments.of(new RequestFailedException(ExceptionReason.VALIDATION_FAILED_OR_ENDPOINT_SPAMMED), HttpStatus.UNAUTHORIZED),
                Arguments.of(new RequestFailedException(ExceptionReason.UNKNOWN), HttpStatus.INTERNAL_SERVER_ERROR),
                Arguments.of(new RequestFailedException(ExceptionReason.REQUEST_FAILED), HttpStatus.INTERNAL_SERVER_ERROR),
                Arguments.of(new RequestFailedException(ExceptionReason.INTERRUPTED), HttpStatus.INTERNAL_SERVER_ERROR),
                Arguments.of(new RequestFailedException(ExceptionReason.INVALID_RESPONSE), HttpStatus.INTERNAL_SERVER_ERROR)
        );
    }

    @Test
    void testStartingAssesssment() throws Exception {

        when(assessmentService.startAssessment(any(Application.class))).thenReturn(new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), application));
        RequestBuilder request = MockMvcRequestBuilders.post("/assessment")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(new ApplicationDTO("id1", "lorem",
                        ApplicationType.API_ONLY, LifecyclePhase.ACTIVE_MAINTENANCE, 10, ProgrammingLanguage.JAVA,
                        DeploymentType.CLOUD)))
                .with(csrf());

        mockMvc.perform(request).andExpect(status().isOk());
    }

    @Test
    void testGettingNormset() throws Exception {
        when(assessmentService.getNormset(any(String.class))).thenReturn(normset);
        RequestBuilder request = MockMvcRequestBuilders.get("/assessment/normset/id1");
        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @Test
    void testUpdatingAssessment() throws Exception {
        RequestBuilder request = MockMvcRequestBuilders.put("/assessment")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(new UpdateDTO("id1",
                        List.of(new MeasurementDTO("Lorem ipsum", new FindingDTO(1, 2, "Lorem ipsum", 100), null, ZonedDateTime.now())))))
                .with(csrf());

        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @ParameterizedTest
    @MethodSource("provideExceptions")
    @DisplayName("test if RequestFailedException become the right HttpStatus")
    void testExceptionHandler(Exception ex, HttpStatus expectedStatus) {
        ResponseStatusException thrownException = controller.exceptionHandler(ex);

        assertEquals(expectedStatus, thrownException.getStatusCode());
    }

    @ParameterizedTest
    @MethodSource("provideRequestfailedExceptions")
    void testResponseStatusExceptionHandler(RequestFailedException ex, HttpStatus expectedStatus) {
        ResponseStatusException thrownException = controller.exceptionHandler(ex);

        assertEquals(expectedStatus, thrownException.getStatusCode());
    }
}
