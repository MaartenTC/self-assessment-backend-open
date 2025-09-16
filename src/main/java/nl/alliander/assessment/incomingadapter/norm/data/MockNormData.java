package nl.alliander.assessment.incomingadapter.norm.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.norm.dto.NormsetDTO;
import nl.alliander.assessment.incomingadapter.incomingacl.data.NormData;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.global.Result;
import nl.alliander.assessment.business.domain.Normset;
import nl.alliander.assessment.business.service.exception.NormsetNotFoundException;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
public class MockNormData implements NormData {
    DTOTranslator translator;

    public MockNormData(DTOTranslator translator) {
        this.translator = translator;
    }

    @Override
    public Result<NormsetNotFoundException, Normset> getNormset() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            NormsetDTO normsetDTO = mapper.readValue(new File("src/main/java/nl/alliander/assessment/incomingadapter/norm/data/norm.json"), NormsetDTO.class);
            return new Ok<>(translator.normsetDtoToNormset(normsetDTO));
        } catch (Exception e) {
            return new Err<>(new NormsetNotFoundException());
        }

    }
}
