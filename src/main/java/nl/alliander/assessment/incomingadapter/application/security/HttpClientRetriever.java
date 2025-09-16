package nl.alliander.assessment.incomingadapter.application.security;

import java.net.http.HttpClient;

public interface HttpClientRetriever {
    HttpClient getHttpClient();
}
