package nl.alliander.assessment.adapterTest.dataTest;

import nl.alliander.assessment.incomingadapter.application.data.GHubRepoData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@TestPropertySource(properties = {"useMock=false"})
class GHubRepoDataIntegrationTest {
    @Autowired
    private GHubRepoData gHubRepoData;

    @Test
    void successfulRequestResultsInRepoData() {
        assertNotNull(gHubRepoData.getApplications());
    }
}
