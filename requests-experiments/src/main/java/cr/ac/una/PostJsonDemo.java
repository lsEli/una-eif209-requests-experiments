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

public final class PostJsonDemo {

    private static final Logger LOGGER =
            Logger.getLogger(PostJsonDemo.class.getName());

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_2)
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

    private static final URI TARGET_URI =
            URI.create("https://httpbin.org/post");

    private PostJsonDemo() {
        throw new UnsupportedOperationException("Utility class");
    }

    static void main() {
        try {
            sendPostRequest();
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Error during HTTPS POST request", e);
            Thread.currentThread().interrupt();
        }
    }

    private static void sendPostRequest()
            throws IOException, InterruptedException {

        var jsonBody = """
                {
                  "curso": "Programación IV",
                  "tema": "HTTP/HTTPS",
                  "ok": true
                }
                """;

        var httpRequest = HttpRequest.newBuilder()
                .uri(TARGET_URI)
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                .build();

        var httpResponse = CLIENT.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        logResponse(httpResponse);
    }

    private static void logResponse(@NotNull HttpResponse<String> httpResponse) {

        LOGGER.info(() -> """
                --- HTTPS POST Response ---
                Status: %d
                """.formatted(httpResponse.statusCode()));

        LOGGER.info("\n--- Headers ---");

        httpResponse.headers()
                .allValues("content-type")
                .forEach(value ->
                        LOGGER.info(() -> "Content-Type: %s".formatted(value))
                );

        LOGGER.info("\n--- Body (first 500 chars) ---");

        var body = httpResponse.body();

        LOGGER.info(() ->
                body.substring(0, Math.min(500, body.length()))
        );
    }
}
