package nl.alliander.assessment.incomingadapter.application.data;

import com.fasterxml.jackson.core.JsonProcessingException;
import nl.alliander.assessment.incomingadapter.application.security.HttpClientRetriever;
import nl.alliander.assessment.incomingadapter.incomingacl.data.ApplicationData;
import nl.alliander.assessment.incomingadapter.incomingacl.translator.DTOTranslator;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import nl.alliander.assessment.incomingadapter.application.security.GHubTokenRetriever;
import nl.alliander.assessment.business.domain.Application;
import nl.alliander.assessment.global.Err;
import nl.alliander.assessment.global.Ok;
import nl.alliander.assessment.global.Result;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

@Component
@ConditionalOnProperty(name = "useMock", havingValue = "false")
public class GHubRepoData implements ApplicationData {

    private final GHubTokenRetriever tokenRetriever;
    private final HttpClientRetriever httpClientRetriever;
    private final DTOTranslator translator;

    public GHubRepoData(GHubTokenRetriever tokenRetriever, HttpClientRetriever httpClientRetriever, DTOTranslator translator) {
        // constructor
        this.tokenRetriever = tokenRetriever;
        this.httpClientRetriever = httpClientRetriever;
        this.translator = translator;
    }

    @Override
    public Result<RequestFailedException, List<Application>> getApplications() {
        try (HttpClient httpClient = httpClientRetriever.getHttpClient()) {
            String token = tokenRetriever.retrieveGHubToken();
            HttpRequest request = buildRequest(token);
            HttpResponse<String> response = getResponse(httpClient, request);
            return new Ok<>(translator.ghubResponseToApplications(response.body()));
        } catch (JsonProcessingException e) {
            return new Err<>(new RequestFailedException(ExceptionReason.INVALID_RESPONSE));
        }
    }

    private HttpRequest buildRequest(String token) {
        return HttpRequest.newBuilder()
                .uri(URI.create("https://api.github.com/user/repos"))
                .headers("Accept", "application/vnd.github+json"
                        , "Authorization", "Bearer " + token
                )
                .GET().build();
    }

    private HttpResponse<String> getResponse(HttpClient httpClient, HttpRequest request) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                switch (response.statusCode()) {
                    case 304:
                        throw new RequestFailedException(ExceptionReason.NOT_MODIFIED);
                    case 401:
                        throw new RequestFailedException(ExceptionReason.NOT_AUTHENTICATED);
                    case 403:
                        throw new RequestFailedException(ExceptionReason.FORBIDDEN);
                    case 422:
                        throw new RequestFailedException(ExceptionReason.VALIDATION_FAILED_OR_ENDPOINT_SPAMMED);
                    default:
                        throw new RequestFailedException(ExceptionReason.UNKNOWN);
                }
            }
            return response;
        } catch (IOException ioe) {
            throw new RequestFailedException(ExceptionReason.REQUEST_FAILED);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RequestFailedException(ExceptionReason.INTERRUPTED);
        }
    }
}
