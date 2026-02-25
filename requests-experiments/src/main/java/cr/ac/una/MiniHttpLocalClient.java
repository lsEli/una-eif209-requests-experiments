package cr.ac.una;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MiniHttpLocalClient {

    private static final Logger LOGGER =
            Logger.getLogger(MiniHttpLocalClient.class.getName());

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_1_1)
                    .connectTimeout(Duration.ofSeconds(5))
                    .build();

    private static final URI TIME_URI =
            URI.create("http://localhost:8080/api/time");

    private static final URI ECHO_URI =
            URI.create("http://localhost:8080/echo");

    private static final Duration REQUEST_TIMEOUT =
            Duration.ofSeconds(5);

    private MiniHttpLocalClient() {
        throw new UnsupportedOperationException("Utility class");
    }

    static void main() {
        try {
            execute();
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Local HTTP client error", e);
            Thread.currentThread().interrupt();
        }
    }

    private static void execute()
            throws IOException, InterruptedException {

        executeGetTime();
        executePostEcho();
    }

    private static void executeGetTime()
            throws IOException, InterruptedException {

        var httpRequest = HttpRequest.newBuilder()
                .uri(TIME_URI)
                .timeout(REQUEST_TIMEOUT)
                .GET()
                .build();

        var httpResponse = CLIENT.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        logResponse("GET /api/time", httpResponse);
    }

    private static void executePostEcho()
            throws IOException, InterruptedException {

        var payload = """
                {
                  "message": "Hola profe",
                  "topic": "HTTP sobre TCP"
                }
                """;

        var httpRequest = HttpRequest.newBuilder()
                .uri(ECHO_URI)
                .timeout(REQUEST_TIMEOUT)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        var httpResponse = CLIENT.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        logResponse("POST /echo", httpResponse);
    }

    private static void logResponse(
            String operation,
            @NotNull HttpResponse<String> httpResponse) {

        LOGGER.info(() -> """
                --- %s ---
                Status: %d
                """.formatted(operation, httpResponse.statusCode()));

        LOGGER.info("\n--- Body (first 500 chars) ---");

        var body = httpResponse.body();

        LOGGER.info(() ->
                body.substring(0, Math.min(500, body.length()))
        );
    }
}
