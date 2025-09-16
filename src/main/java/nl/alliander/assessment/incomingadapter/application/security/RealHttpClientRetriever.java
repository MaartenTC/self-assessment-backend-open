package nl.alliander.assessment.incomingadapter.application.security;

import org.springframework.stereotype.Component;

import java.net.http.HttpClient;

@Component
public class RealHttpClientRetriever implements HttpClientRetriever {
    public HttpClient getHttpClient() {
        return HttpClient.newHttpClient();
    }
}
