package org.example;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import tools.jackson.databind.json.JsonMapper;

public class RegistrarApiClient {

    private final HttpClient httpClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    public RegistrarApiClient(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public CompletableFuture<CsrfResponse> fetchCsrf() {
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:6767/api/csrf"))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Сервер вернул HTTP " + response.statusCode());
                    }

                    return jsonMapper.readValue(response.body(), CsrfResponse.class);
                });
    }

    public CompletableFuture<HttpResponse<String>> goLogin(String login, String password, CsrfResponse csrf) {
        String formBody = "username=" + encodeFormValue(login)
                + "&password=" + encodeFormValue(password)
                + "&" + encodeFormValue(csrf.parameterName()) + "=" + encodeFormValue(csrf.token());

        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:6767/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    public CompletableFuture<RegistrarProfile> fetchProfile() {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://localhost:6767/api/registrar/me"))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Профиль: HTTP " + response.statusCode());
                    }
                    return jsonMapper.readValue(response.body(), RegistrarProfile.class);
                });
    }

    public CompletableFuture<PatientProfile> searchPatientByOms(String oms){

        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:6767/api/registrar/patients/search?oms="
                        + encodeFormValue(oms)))
                .GET()
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new IllegalStateException("Сервер вернул HTTP " + response.statusCode());
                    }

                    return jsonMapper.readValue(response.body(), PatientProfile.class);
                });
    }

    private static String encodeFormValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
