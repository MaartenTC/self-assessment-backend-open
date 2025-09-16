package nl.alliander.assessment.incomingadapter.application.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(name = "usePersonalToken", matchIfMissing = true, havingValue = "false")
public class GHubFlowRetriever implements GHubTokenRetriever {
    private final GHubDeviceFlow deviceFlow;

    public GHubFlowRetriever(GHubDeviceFlow deviceFlow) {
        this.deviceFlow = deviceFlow;
    }

    @Override
    public String retrieveGHubToken() {
        return deviceFlow.authenticateDevice();
    }
}
