package nl.alliander.assessment.incomingadapter.application.security;


import nl.alliander.assessment.incomingadapter.application.security.exceptions.ExceptionReason;
import nl.alliander.assessment.incomingadapter.application.security.exceptions.RequestFailedException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.http.HttpClient;
import java.io.IOException;
import java.net.URI;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@Component
public class GHubDeviceFlow {
    private static final Logger logger = LoggerFactory.getLogger(GHubDeviceFlow.class);
    private final HttpClientRetriever httpClientRetriever;
    private final String clientId;
    private final int maxTime;

    public GHubDeviceFlow(HttpClientRetriever httpClientRetriever, @Value("${client.id}") String clientId, @Value("${max.response.time}") int maxTime) {
        this.httpClientRetriever = httpClientRetriever;
        this.clientId = clientId;
        this.maxTime = maxTime;
    }

    public String authenticateDevice() {
        /**
         * Use the Httpclient to first get a device code and then use that device code to get an access token
         */
        try (HttpClient client = httpClientRetriever.getHttpClient()) {
            JSONObject deviceCodeResponse = getDeviceCode(client);
            return getAccessToken(client, deviceCodeResponse.getString("device_code"), deviceCodeResponse.getInt("interval"));
        } catch (IOException e) {
            throw new RequestFailedException(ExceptionReason.REQUEST_FAILED);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            throw new RequestFailedException(ExceptionReason.INTERRUPTED);
        } catch (Exception e) {
            throw new RequestFailedException(ExceptionReason.UNKNOWN);
        }
    }

    private JSONObject getDeviceCode(HttpClient httpClient) throws IOException, InterruptedException {
        // https://www.baeldung.com/java-httpclient-post
        // https://docs.github.com/en/enterprise-cloud@latest/apps/creating-github-apps/authenticating-with-a-github-app/generating-a-user-access-token-for-a-github-app

        String param1 = "client_id=" + clientId;
        HttpRequest deviceCodeUri = HttpRequest.newBuilder()
                .uri(URI.create("https://github.com/login/device/code?" + param1))
                .headers("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();
        HttpResponse<String> response = httpClient.send(deviceCodeUri, HttpResponse.BodyHandlers.ofString());
        JSONObject body = new JSONObject(response.body());
        logger.info("enter {} at https://github.com/login/device/", body.get("user_code"));
        return body;
    }

    private String getAccessToken(HttpClient httpClient, String deviceCode, int interval) throws InterruptedException, IOException {
        /**
         * param client: client used to get the device code
         * param device_code: 40 character string used to verify device
         * param interval: interval that cannot be exceeded to prevent slow_down error
         */
        String param1 = "client_id=" + clientId;
        String param2 = "&device_code=" + deviceCode;
        String param3 = "&grant_type=" + "urn:ietf:params:oauth:grant-type:device_code";

        HttpRequest checkAuthUri = HttpRequest.newBuilder()
                .uri(URI.create("https://github.com/login/oauth/access_token?" + param1 + param2 + param3))
                .headers("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody())
                .build();

        int counter = 0;
        while (counter < maxTime) {
            HttpResponse<String> authResponse = httpClient.send(checkAuthUri, HttpResponse.BodyHandlers.ofString());
            String responseBody = authResponse.body();
            logger.info(responseBody);
            if (authResponse.body().contains("access_token")) {
                JSONObject bodyJson = new JSONObject(authResponse.body());
                return (String) bodyJson.get("access_token");
            }
            counter++;
            Thread.sleep((long) interval * 1000);
        }
        throw new InterruptedException();
    }
}

