package nl.alliander.assessment.incomingadapter.incomingacl.data;

import nl.alliander.assessment.global.Result;
import nl.alliander.assessment.business.domain.Normset;
import nl.alliander.assessment.business.service.exception.NormsetNotFoundException;


public interface NormData {
    Result<NormsetNotFoundException, Normset> getNormset();
}
