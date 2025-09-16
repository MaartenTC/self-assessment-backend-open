package nl.alliander.assessment.adapterTest.anticorruption;

import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.assessment.dto.CorrectionDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.FindingDTO;
import nl.alliander.assessment.incomingadapter.assessment.dto.MeasurementDTO;
import nl.alliander.assessment.business.domain.Correction;
import nl.alliander.assessment.business.domain.Finding;
import nl.alliander.assessment.business.domain.Measurement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DTOMapperTest {
    private DTOTranslator translator;

    @BeforeEach
    void setup() {
        translator = Mappers.getMapper(DTOTranslator.class);

    }

    @Test
    void measurementDTOToMeasurementTestWithCorrection() {
        ZonedDateTime now = ZonedDateTime.now();
        MeasurementDTO measurementDTO = new MeasurementDTO("meting gedaan", new FindingDTO(1, 2, "text", 100), new CorrectionDTO("hee hoo peanuts", 80), now);
        Measurement expectedMeasurement = new Measurement("meting gedaan", new Finding(1, 2, "text", 100), new Correction("hee hoo peanuts", 80), now);

        Measurement actualMeasurement = translator.measurementDTOToMeasurement(measurementDTO);
        assertEquals(expectedMeasurement, actualMeasurement);
    }
}
