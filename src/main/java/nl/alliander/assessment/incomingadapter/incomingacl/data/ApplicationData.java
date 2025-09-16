package nl.alliander.assessment.incomingadapter.incomingacl.data;


import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.global.Result;

import java.util.List;

public interface ApplicationData {
    Result<RequestFailedException, List<Application>> getApplications();

}
