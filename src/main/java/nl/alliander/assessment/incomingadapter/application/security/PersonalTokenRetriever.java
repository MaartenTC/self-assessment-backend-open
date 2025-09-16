package nl.alliander.assessment.incomingadapter.application.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;


@Component
@ConditionalOnProperty(name = "usePersonalToken", havingValue = "true")
public class PersonalTokenRetriever implements GHubTokenRetriever {

    private final String personalToken;

    public PersonalTokenRetriever(@Value("${ghub.pat}") String personalToken) {
        this.personalToken = personalToken;
    }

    @Override
    public String retrieveGHubToken() {
        return personalToken;
    }
}
