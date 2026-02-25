package cr.ac.una;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RawTcpHttpGet {

    private static final Logger LOGGER =
            Logger.getLogger(RawTcpHttpGet.class.getName());

    private static final String HOST = "example.com";
    private static final int PORT = 80;
    private static final Duration TIMEOUT = Duration.ofSeconds(10);

    private RawTcpHttpGet() {
        throw new UnsupportedOperationException("Utility class");
    }

    static void main() {
        try {
            executeRequest();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "TCP/HTTP communication error", e);
        }
    }

    private static void executeRequest() throws IOException {

        var httpRequest = buildHttpRequest();

        try (var socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(HOST, PORT),
                    (int) TIMEOUT.toMillis()
            );

            socket.setSoTimeout((int) TIMEOUT.toMillis());

            sendRequest(socket, httpRequest);

            var response = readResponse(socket);

            logResponse(response);
        }
    }

    @Contract(pure = true)
    private static @NotNull String buildHttpRequest() {
        return """
                GET / HTTP/1.1\r
                Host: %s\r
                User-Agent: JavaRawTCP/25\r
                Accept: text/html\r
                Connection: close\r
                \r
                """.formatted(HOST);
    }

    private static void sendRequest(@NotNull Socket socket, @NotNull String request)
            throws IOException {

        var outputStream = socket.getOutputStream();
        outputStream.write(request.getBytes(StandardCharsets.UTF_8));
        outputStream.flush();
    }

    private static @NotNull String readResponse(@NotNull Socket socket)
            throws IOException {

        var inputStream = socket.getInputStream();
        return new String(
                inputStream.readAllBytes(),
                StandardCharsets.UTF_8
        );
    }

    private static void logResponse(String response) {

        LOGGER.info("\n=== RESPONSE (HTTP sobre TCP) ===");

        LOGGER.info(() ->
                response.substring(0, Math.min(1000, response.length()))
        );
    }
}
