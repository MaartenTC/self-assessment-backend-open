package nl.alliander.assessment.adapterTest;

import org.mockito.ArgumentMatcher;

import java.net.http.HttpRequest;

public class RequestMatcher implements ArgumentMatcher<HttpRequest> {
    // https://www.baeldung.com/mockito-argument-matchers
    String url;
    public RequestMatcher(String url) {
        this.url = url;
    }
    @Override
    public boolean matches(HttpRequest httpRequest) {
        return httpRequest.uri().toString().contains(url);
    }
}
