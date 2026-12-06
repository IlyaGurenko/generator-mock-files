package ru.itone.illya4gurenko.service.dispatcher;

import ru.itone.illya4gurenko.config.Base;
import ru.itone.illya4gurenko.dto.DispatcherRegisterRequestDto;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;

/**
 * http-клиент для взаимодействия с сервисом {@code app-dispatcher}
 */
public class DispatcherClient extends Base {

    private static final DispatcherClient INSTANCE = new DispatcherClient();

    private final HttpClient httpClient;

    private DispatcherClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    public static DispatcherClient getInstance() {
        return INSTANCE;
    }

    /**
     * отправляет пачку счетов на {@code POST /register-account}
     */
    public HttpResponse<String> registerAccount(String jsonBody) throws IOException, InterruptedException {
        return registerAccount(config.getDispatcherUrl(), jsonBody);
    }

    public HttpResponse<String> registerAccount(String baseUrl, String jsonBody)
            throws IOException, InterruptedException {
        String url = normalizeBaseUrl(baseUrl) + "/register-account";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/json")
                .header("Authorization", buildBasicAuthHeader())
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    /**
     * запрашивает статус регистрации пачки по {@code GET /check-register/{uuid}}
     */
    public HttpResponse<String> checkRegister(UUID batchUuid) throws IOException, InterruptedException {
        return checkRegister(config.getDispatcherUrl(), batchUuid);
    }

    public HttpResponse<String> checkRegister(String baseUrl, UUID batchUuid)
            throws IOException, InterruptedException {
        String url = normalizeBaseUrl(baseUrl) + "/check-register/" + batchUuid;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", buildBasicAuthHeader())
                .GET()
                .build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    public String serializeRequest(DispatcherRegisterRequestDto dto) throws IOException {
        return objectMapper.writeValueAsString(dto);
    }

    private String buildBasicAuthHeader() {
        String raw = config.getDispatcherUsername() + ":" + config.getDispatcherPassword();
        return "Basic " + Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private String normalizeBaseUrl(String baseUrl) {
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
