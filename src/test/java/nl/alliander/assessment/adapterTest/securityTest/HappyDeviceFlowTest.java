package nl.alliander.assessment.adapterTest.securityTest;

import nl.alliander.assessment.incomingadapter.application.security.HttpClientRetriever;
import nl.alliander.assessment.incomingadapter.application.security.GHubDeviceFlow;
import nl.alliander.assessment.adapterTest.RequestMatcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {"max.response.time=1"})
class HappyDeviceFlowTest {
    @MockitoBean
    HttpClientRetriever httpClientRetriever;
    @Mock
    HttpClient httpClient;
    @Mock
    HttpResponse<String> deviceCodeResponse;
    @Mock
    HttpResponse<String> accessTokenResponse;
    @Autowired
    GHubDeviceFlow gHubDeviceFlow;

    @BeforeEach
    void init() {

        when(httpClientRetriever.getHttpClient()).thenReturn(httpClient);
        when(deviceCodeResponse.body()).thenReturn("{\"user_code\" : \"12345\",\"device_code\" : \"12345\", \"interval\" : 0}");
        when(accessTokenResponse.body()).thenReturn("{\"access_token\" : \"12345\"}");
    }

    @Test
    void testSuccessfulAuthentication() throws IOException, InterruptedException {
        RequestMatcher deviceCodeMatcher = new RequestMatcher("https://github.com/login/device/code");
        RequestMatcher accessTokenMatcher = new RequestMatcher("https://github.com/login/oauth/access_token");
        when(httpClient.send(
                argThat(request -> request != null && deviceCodeMatcher.matches(request)),
                any(HttpResponse.BodyHandler.class))).thenReturn(deviceCodeResponse);

        when(httpClient.send(
                argThat(request -> request != null && accessTokenMatcher.matches(request)),
                any(HttpResponse.BodyHandler.class))).thenReturn(accessTokenResponse);
        String responseBody = gHubDeviceFlow.authenticateDevice();
        assertNotNull(responseBody);

    }
}
