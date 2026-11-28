package org.example;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import tools.jackson.databind.json.JsonMapper;

public class RegistrarApiClient {

    private final HttpClient httpClient;
    private final JsonMapper jsonMapper = JsonMapper.builder().build();
    private final URI serverUri;

    public RegistrarApiClient(HttpClient httpClient, URI serverUri) {
        this.httpClient = httpClient;
        this.serverUri = serverUri;
    }



    public CompletableFuture<CsrfResponse> fetchCsrf() {
        HttpRequest request = HttpRequest.newBuilder(serverUri.resolve("/api/csrf"))
                .GET()
                .build();

        return readJson(request, CsrfResponse.class);
    }

    public CompletableFuture<HttpResponse<String>> goLogin(String login, String password, CsrfResponse csrf) {
        String formBody = "username=" + encodeFormValue(login)
                + "&password=" + encodeFormValue(password)
                + "&" + encodeFormValue(csrf.parameterName()) + "=" + encodeFormValue(csrf.token());

        HttpRequest request = HttpRequest.newBuilder(serverUri.resolve("/login"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formBody))
                .build();

        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

    public CompletableFuture<RegistrarProfile> fetchProfile() {
        HttpRequest request = HttpRequest.newBuilder(serverUri.resolve("/api/registrar/me"))
                .GET()
                .build();

        return readJson(request, RegistrarProfile.class);
    }

    public CompletableFuture<PatientProfile> searchPatientByOms(String oms) {
        HttpRequest request = HttpRequest.newBuilder(serverUri.resolve("/api/registrar/patients/search?oms=" +
                        encodeFormValue(oms)))
                .GET()
                .build();

        return readJson(request, PatientProfile.class);
    }

    private <T> CompletableFuture<T> readJson(HttpRequest request, Class<T> type) {
        return httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() != 200) {
                        throw new RequestFailure(response.statusCode());
                    }

                    return jsonMapper.readValue(response.body(), type);
                });
    }

    static Throwable requestCause(Throwable error) {
        return error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
    }

    static final class RequestFailure extends IllegalStateException {

        private final int statusCode;

        RequestFailure(int statusCode) {
            super("Сервер вернул HTTP " + statusCode);
            this.statusCode = statusCode;
        }

        int statusCode() {
            return statusCode;
        }
    }

    private static String encodeFormValue(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
