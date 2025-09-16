package nl.alliander.assessment.adapterTest.apiTest;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;

import nl.alliander.assessment.outgoingadapter.outgoingacl.data.AssessmentData;
import nl.alliander.assessment.incomingadapter.application.dto.ApplicationDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.FindingDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.MeasurementDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.UpdateDTO;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.global.Result;
import nl.alliander.assessment.business.domain.*;
import nl.alliander.assessment.business.service.exception.AssessmentNotFoundException;
import nl.alliander.assessment.global.enums.ApplicationType;
import nl.alliander.assessment.global.enums.DeploymentType;
import nl.alliander.assessment.global.enums.LifecyclePhase;
import nl.alliander.assessment.global.enums.ProgrammingLanguage;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.io.File;
import java.io.IOException;
import java.time.ZonedDateTime;
import java.util.List;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@Slf4j
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class AssessmentControllerIntegrationTest {
    @Autowired
    private AssessmentData assessmentData;
    @Autowired
    private ObjectMapper jacksonObjectMapper;
    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DTOTranslator translator;


    @BeforeAll
    void setUp() throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Application[] applications = mapper.readValue(new File("src/main/java/nl/alliander/assessment/incomingadapter/application/data/application.json"), Application[].class);
        for (Application application : applications) {
            Assessment assessment = new Assessment(ZonedDateTime.now(), ZonedDateTime.now(), application);
            assessmentData.save(assessment);
        }
    }


    @Test
    void updatingAssessmentAddsMeasurements() throws Exception {
        Result<AssessmentNotFoundException, Assessment> assessmentBefore = assessmentData.findAssessmentByApplicationId("id1");
        int sizeBefore = switch (assessmentBefore) {
            case Ok<AssessmentNotFoundException, Assessment> ok -> ok.value().measurements().size();
            case Err<AssessmentNotFoundException, Assessment> err -> throw err.error();
        };

        List<MeasurementDTO> measurementDTO = List.of(new MeasurementDTO("lorem ipsum", new FindingDTO(1, 2, "lorem ipsum", 100), null, ZonedDateTime.now()));


        UpdateDTO updateDTO = new UpdateDTO("id1", measurementDTO);
        RequestBuilder request = MockMvcRequestBuilders.put("/assessment")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(updateDTO))
                .with(csrf());

        mockMvc.perform(request)
                .andExpect(status().isOk());

        int sizeAfter = switch (assessmentData.findAssessmentByApplicationId("id1")) {
            case Ok<AssessmentNotFoundException, Assessment> ok -> ok.value().measurements().size();
            case Err<AssessmentNotFoundException, Assessment> err -> throw err.error();
        };

        assertEquals(sizeBefore + 1, sizeAfter);
    }

    @Test
    void startingAssessmentTest() throws Exception {
        Result<AssessmentNotFoundException, Assessment> assessmentBefore = assessmentData.findAssessmentByApplicationId("id2009");
        assertTrue(assessmentBefore.isErr());
        ApplicationDTO applicationForm = new ApplicationDTO("id2009", "Minecraft",
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null);


        RequestBuilder request = MockMvcRequestBuilders.post("/assessment")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(applicationForm))
                .with(csrf());

        mockMvc.perform(request)
                .andExpect(status().isOk());

        assertFalse(assessmentData.findAssessmentByApplicationId("id2009").isErr());
    }

    @Test
    void startingExistingAssessmentTest() throws Exception {
        Ok<AssessmentNotFoundException, Assessment> assessmentBefore = (Ok<AssessmentNotFoundException, Assessment>) assessmentData.findAssessmentByApplicationId("id1");
        assertTrue(assessmentBefore.isOk());
        ApplicationDTO applicationForm = new ApplicationDTO("id1", assessmentBefore.value().application().name(),
                ApplicationType.FULL_STACK, LifecyclePhase.DEVELOPMENT, 15, ProgrammingLanguage.JAVA, null);

        RequestBuilder request = MockMvcRequestBuilders.post("/assessment")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(applicationForm))
                .with(csrf());

        mockMvc.perform(request)
                .andExpect(status().isOk());
    }

    @Test
    void updatingsApplicationContextTest() throws Exception {

        Ok<AssessmentNotFoundException, Application> assessmentBefore = (Ok<AssessmentNotFoundException, Application>) assessmentData.getApplicationFromAssessment("id1");
        Application applicationBefore = assessmentBefore.value();

        ApplicationDTO applicationUpdate = new ApplicationDTO(applicationBefore.applicationId(), applicationBefore.name(),
                ApplicationType.FULL_STACK, LifecyclePhase.ACTIVE_MAINTENANCE, 15, ProgrammingLanguage.JAVA, DeploymentType.CLOUD);

        RequestBuilder request = MockMvcRequestBuilders.patch("/assessment/application")
                .contentType("application/json")
                .content(jacksonObjectMapper.writeValueAsString(applicationUpdate))
                .with(csrf());

        mockMvc.perform(request)
                .andExpect(status().isOk());

        Ok<AssessmentNotFoundException, Application> applicationAfterResult = (Ok<AssessmentNotFoundException, Application>) assessmentData.getApplicationFromAssessment("id1");
        Application applicationAfter = applicationAfterResult.value();
        assertEquals(applicationBefore.applicationId(), applicationAfter.applicationId());
        assertEquals(applicationBefore.name(), applicationAfter.name());
        assertNotEquals(applicationBefore.type(), applicationAfter.type());
        assertNotEquals(applicationBefore.lifecyclePhase(), applicationAfter.lifecyclePhase());
        assertNotEquals(applicationBefore.systemSize(), applicationAfter.systemSize());
        assertEquals(applicationBefore.language(), applicationAfter.language());
        assertNotEquals(applicationBefore.deploymentType(), applicationAfter.deploymentType());
    }

    @Test
    void gettingNormsetTest() throws Exception {
        RequestBuilder request = MockMvcRequestBuilders.get("/assessment/normset/id1");
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").isNotEmpty())
                .andExpect(jsonPath("$.norms").isNotEmpty());
    }

    @Test
    void gettingApplicationTest() throws Exception {
        RequestBuilder request = MockMvcRequestBuilders.get("/assessment/application/id1");
        mockMvc.perform(request)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value("id1"));
    }
}
