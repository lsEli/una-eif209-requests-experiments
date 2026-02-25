package cr.ac.una;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class HttpsHttpClientDemo {

    private static final Logger LOGGER =
            Logger.getLogger(HttpsHttpClientDemo.class.getName());

    private static final HttpClient CLIENT =
            HttpClient.newBuilder()
                    .version(HttpClient.Version.HTTP_2)
                    .connectTimeout(Duration.ofSeconds(10))
                    .followRedirects(HttpClient.Redirect.NORMAL)
                    .build();

    private HttpsHttpClientDemo() {
        throw new UnsupportedOperationException("Utility class");
    }

    static void main() {
        try {
            sendRequest();
        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, "Error during HTTPS httpRequest", e);
            Thread.currentThread().interrupt();
        }
    }

    private static void sendRequest()
            throws IOException, InterruptedException {

        var httpRequest = HttpRequest.newBuilder()
                .uri(URI.create("https://example.com"))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        var httpResponse = CLIENT.send(
                httpRequest,
                HttpResponse.BodyHandlers.ofString()
        );

        LOGGER.info(() -> """
                --- HTTPS Response ---
                Status: %d
                """.formatted(httpResponse.statusCode()));

        LOGGER.info("\n--- Headers ---");
        httpResponse.headers().allValues("content-type")
                .forEach(value -> LOGGER.info("Content-Type: %s".formatted(value)));

        LOGGER.info("\n--- Body (first 500 chars) ---");

        var body = httpResponse.body();
        LOGGER.info(() -> body.substring(0, Math.min(500, body.length())));
    }
}
