package de.starwit.auth.samplewebapp.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserApiIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private HttpClient http;

    @BeforeEach
    void setUp() {
        http = HttpClient.newHttpClient();
    }

    @Test
    void supportsUserCrudLifecycle() throws Exception {
        HttpResponse<String> createdResponse = request(
                "POST",
                "/api/users",
                userJson("Ada", "Lovelace", "1815-12-10"));

        assertThat(createdResponse.statusCode()).isEqualTo(201);
        Matcher idMatcher = Pattern.compile("\"id\":\"([0-9a-f-]+)\"").matcher(createdResponse.body());
        assertThat(idMatcher.find()).isTrue();
        String id = idMatcher.group(1);
        assertThat(createdResponse.body()).contains("\"firstname\":\"Ada\"", "\"birthday\":\"1815-12-10\"");
        assertThat(createdResponse.headers().firstValue("location")).contains("/api/users/" + id);

        HttpResponse<String> foundResponse = request("GET", "/api/users/" + id, null);
        assertThat(foundResponse.statusCode()).isEqualTo(200);
        assertThat(foundResponse.body()).contains("\"lastname\":\"Lovelace\"");

        HttpResponse<String> updatedResponse = request(
                "PUT",
                "/api/users/" + id,
                userJson("Augusta", "King", "1815-12-10"));
        assertThat(updatedResponse.statusCode()).isEqualTo(200);
        assertThat(updatedResponse.body()).contains("\"firstname\":\"Augusta\"");

        HttpResponse<String> listResponse = request("GET", "/api/users", null);
        assertThat(listResponse.statusCode()).isEqualTo(200);
        assertThat(listResponse.body()).contains("\"id\":\"" + id + "\"");

        HttpResponse<String> deletedResponse = request("DELETE", "/api/users/" + id, null);
        assertThat(deletedResponse.statusCode()).isEqualTo(204);
        assertThat(request("GET", "/api/users/" + id, null).statusCode()).isEqualTo(404);
    }

    @Test
    void rejectsInvalidUsersAndReturnsNotFoundForUnknownIds() throws Exception {
        HttpResponse<String> invalidResponse = request(
                "POST",
                "/api/users",
                userJson(" ", "Lovelace", "1815-12-10"));
        assertThat(invalidResponse.statusCode()).isEqualTo(400);

        assertThat(request("GET", "/api/users/" + UUID.randomUUID(), null).statusCode()).isEqualTo(404);
    }

    @Test
    void servesStaticPageAndOpenApiDescription() throws Exception {
        HttpResponse<String> page = request("GET", "/", null);
        assertThat(page.statusCode()).isEqualTo(200);
        assertThat(page.body()).contains("Sample Web App", "/swagger-ui.html");

        HttpResponse<String> openApi = request("GET", "/v3/api-docs", null);
        assertThat(openApi.statusCode()).isEqualTo(200);
        assertThat(openApi.body()).contains("\"/api/users\"");

        HttpResponse<String> swaggerUi = request("GET", "/swagger-ui.html", null);
        assertThat(swaggerUi.statusCode()).isIn(200, 301, 302, 307, 308);
    }

    private HttpResponse<String> request(String method, String path, String body)
            throws IOException, InterruptedException {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        return http.send(request.method(
                        method,
                        body == null
                                ? HttpRequest.BodyPublishers.noBody()
                                : HttpRequest.BodyPublishers.ofString(body))
                .build(), HttpResponse.BodyHandlers.ofString());
    }

    private String userJson(String firstname, String lastname, String birthday) {
        return "{\"firstname\":\"" + firstname
                + "\",\"lastname\":\"" + lastname
                + "\",\"birthday\":\"" + birthday + "\"}";
    }
}
