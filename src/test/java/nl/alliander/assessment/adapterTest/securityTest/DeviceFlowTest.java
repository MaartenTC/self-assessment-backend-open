package nl.alliander.assessment.adapterTest.securityTest;

import nl.alliander.assessment.incomingadapter.application.security.HttpClientRetriever;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.incomingadapter.application.security.GHubDeviceFlow;
import org.junit.jupiter.api.BeforeEach;

import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {"max.response.time=0"})
class DeviceFlowTest {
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
    void exceptionIsThrownWhenRequestFails() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(IOException.class);
        RequestFailedException exception = assertThrows(RequestFailedException.class, gHubDeviceFlow::authenticateDevice);
        assertEquals(ExceptionReason.REQUEST_FAILED, exception.getReason());
    }

    @Test
    void unexpectedExceptionsAreCaught() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(RuntimeException.class);
        RequestFailedException exception = assertThrows(RequestFailedException.class, gHubDeviceFlow::authenticateDevice);
        assertEquals(ExceptionReason.UNKNOWN, exception.getReason());
    }

    @Test
    void testIfThreadGetsInterruptedWhenUserTakesTooLong() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(deviceCodeResponse);
        RequestFailedException exception = assertThrows(RequestFailedException.class, gHubDeviceFlow::authenticateDevice);
        assertEquals(ExceptionReason.INTERRUPTED, exception.getReason());

    }


}
