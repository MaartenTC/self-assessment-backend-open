package nl.alliander.assessment.adapterTest.dataTest;


import nl.alliander.assessment.incomingadapter.incomingacl.data.ApplicationData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@TestPropertySource(properties = {"useMock=true"})
class MockApplicationDataTest {
    @Autowired
    ApplicationData applicationData;

    @Test
    void getApplicationsTest() {
        assertNotNull(applicationData.getApplications());
        assertTrue(applicationData.getApplications().isOk());
    }
}
