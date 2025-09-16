package nl.alliander.assessment.adapterTest.dataTest;


import com.fasterxml.jackson.core.JsonProcessingException;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;

import nl.alliander.assessment.incomingadapter.application.data.GHubRepoData;
import nl.alliander.assessment.incomingadapter.application.security.HttpClientRetriever;

import nl.alliander.assessment.incomingadapter.application.security.GHubTokenRetriever;

import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
@TestPropertySource(properties = {"useMock=false"})
class GHubRepoDataTest {
    @MockitoBean
    GHubTokenRetriever personalTokenRetriever;
    @MockitoBean
    HttpClientRetriever httpClientRetriever;
    @MockitoBean
    DTOTranslator responseMapper;
    @Mock
    HttpClient httpClient;
    @Mock
    HttpResponse<String> httpResponse;
    @Autowired
    GHubRepoData repoData;

    @BeforeEach
    void init() {
        when(httpClientRetriever.getHttpClient()).thenReturn(httpClient);
    }

    @ParameterizedTest
    @MethodSource("generateHttpResponses")
    @DisplayName("test if invalid token requests are handled properly")
    void unauthorizedRequestTest(int statusCode, ExceptionReason expectedReason) throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(statusCode);
        RequestFailedException exception = assertThrows(RequestFailedException.class, repoData::getApplications);
        assertEquals(expectedReason, exception.getReason());
    }

    static Stream<Arguments> generateHttpResponses() {
        return Stream.of(
                Arguments.of(304, ExceptionReason.NOT_MODIFIED),
                Arguments.of(401, ExceptionReason.NOT_AUTHENTICATED),
                Arguments.of(403, ExceptionReason.FORBIDDEN),
                Arguments.of(422, ExceptionReason.VALIDATION_FAILED_OR_ENDPOINT_SPAMMED),
                Arguments.of(100, ExceptionReason.UNKNOWN)
        );
    }

    @Test
    void failedRequestsResultsInError() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(IOException.class);
        RequestFailedException exception = assertThrows(RequestFailedException.class, repoData::getApplications);
        assertEquals(ExceptionReason.REQUEST_FAILED, exception.getReason());
    }

    @Test
    void interruptedRequestsResultsInError() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenThrow(InterruptedException.class);
        RequestFailedException exception = assertThrows(RequestFailedException.class, repoData::getApplications);
        assertEquals(ExceptionReason.INTERRUPTED, exception.getReason());
    }

    @Test
    void testIfJsonExceptionGetsCaught() throws IOException, InterruptedException {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class))).thenReturn(httpResponse);
        when(httpResponse.statusCode()).thenReturn(200);
        when(responseMapper.ghubResponseToApplications(any())).thenThrow(JsonProcessingException.class);
        Result<RequestFailedException, List<Application>> result = repoData.getApplications();
        assertTrue(result.isErr());
        Err<RequestFailedException, List<Application>> err = (Err<RequestFailedException, List<Application>>) result;
        assertEquals(ExceptionReason.INVALID_RESPONSE, err.error().getReason());
    }

}
