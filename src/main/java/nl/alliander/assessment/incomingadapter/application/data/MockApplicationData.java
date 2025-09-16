package nl.alliander.assessment.incomingadapter.application.data;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import nl.alliander.assessment.incomingadapter.incomingacl.data.ApplicationData;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.application.dto.ApplicationDTO;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.global.Result;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.List;

@Component
@ConditionalOnProperty(name = "useMock", havingValue = "true", matchIfMissing = true)
public class MockApplicationData implements ApplicationData {
    private final DTOTranslator translator;

    public MockApplicationData(DTOTranslator translator) {
        this.translator = translator;
    }

    @Override
    public Result<RequestFailedException, List<Application>> getApplications() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            List<ApplicationDTO> applications = mapper.readValue(new File("src/main/java/nl/alliander/assessment/incomingadapter/application/data/application.json"), new TypeReference<>() {
            });
            return new Ok<>(applications.stream().map(translator::applicationDTOToApplication).toList());
        } catch (Exception e) {
            return new Err<>(new RequestFailedException(ExceptionReason.UNKNOWN));
        }

    }
}

