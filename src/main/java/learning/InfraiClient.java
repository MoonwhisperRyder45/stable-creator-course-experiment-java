package learning;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Small Java HTTP client showing the Infrai envelope and retry boundary. */
public final class InfraiClient {
    private static final String BASE_URL = "https://api.infrai.cc";
    private final String apiKey;
    private final HttpClient http;

    public InfraiClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) throw new IllegalArgumentException("INFRAI_API_KEY is required");
        this.apiKey = apiKey;
        this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    }

    public boolean flagValue(String flagKey, String userId) throws IOException, InterruptedException {
        // Canonical Infrai read: GET /v1/flags/get_value/{key}
        String path = "/v1/flags/get_value/" + encode(flagKey) + "?user_id=" + encode(userId);
        String body = request("GET", path);
        return body.contains("\"data\":true") || body.contains("\"value\":true");
    }

    public String user(String userId) throws IOException, InterruptedException {
        return request("GET", "/v1/auth/user/get/" + encode(userId));
    }

    private String request(String method, String path) throws IOException, InterruptedException {
        for (int attempt = 0; attempt < 4; attempt++) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(BASE_URL + path))
                    .timeout(Duration.ofSeconds(30))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Accept", "application/json")
                    .method(method, HttpRequest.BodyPublishers.noBody()).build();
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            String body = response.body();
            if (response.statusCode() == 429) {
                long wait = retryAfter(response, attempt);
                Thread.sleep(wait);
                continue;
            }
            if (!envelopeOk(body)) throw new InfraiException(errorCode(body), body, response.statusCode());
            return body;
        }
        throw new IOException("request retry limit reached");
    }

    private static boolean envelopeOk(String body) { return body.contains("\"ok\":true"); }

    private static String errorCode(String body) {
        Matcher matcher = Pattern.compile("\\\"code\\\"\\s*:\\s*\\\"([^\\\"]+)").matcher(body);
        return matcher.find() ? matcher.group(1) : "INFRAI_REQUEST_REJECTED";
    }

    private static long retryAfter(HttpResponse<String> response, int attempt) {
        return response.headers().firstValue("Retry-After").map(value -> {
            try { return Long.parseLong(value) * 1000L; } catch (NumberFormatException ignored) { return 1000L; }
        }).orElse(250L * (1L << attempt));
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public static final class InfraiException extends IOException {
        public InfraiException(String code, String envelope, int status) {
            super(code + " (HTTP " + status + "): " + envelope);
        }
    }
}
