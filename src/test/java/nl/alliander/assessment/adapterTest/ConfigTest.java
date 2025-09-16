package nl.alliander.assessment.adapterTest;


import nl.alliander.assessment.incomingadapter.application.security.GHubTokenRetriever;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class ConfigTest {
    @Value("${client.id}")
    private String clientId;

    @Value("${ghub.pat}")
    private String ghubPat;
    @Autowired
    GHubTokenRetriever gHubTokenRetriever;

    @Test
    @DisplayName("Test if necessary environment variables are set")
    void repoDataConfigTest() {
        assertNotNull(clientId);
        assertNotNull(ghubPat);
    }

    @Test
    void testIfConfigBeansAreLoaded() {
        assertNotNull(gHubTokenRetriever);
    }
}

