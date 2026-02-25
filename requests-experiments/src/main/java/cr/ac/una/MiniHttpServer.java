package cr.ac.una;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class MiniHttpServer {

    private static final Logger LOGGER =
            Logger.getLogger(MiniHttpServer.class.getName());

    private static final int PORT = 8080;
    private static final Charset UTF8 = StandardCharsets.UTF_8;

    private static final String CT_HTML = "text/html; charset=utf-8";
    private static final String CT_JSON = "application/json; charset=utf-8";
    private static final String CT_TEXT = "text/plain; charset=utf-8";

    private static final int MAX_BODY_BYTES = 64 * 1024;

    private MiniHttpServer() {
        throw new UnsupportedOperationException("Utility class");
    }

    static void main() {
        try {
            startServer();
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to start server", e);
        }
    }

    private static void startServer() throws IOException {
        var server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", MiniHttpServer::handleRoot);
        server.createContext("/api/time", MiniHttpServer::handleTime);
        server.createContext("/echo", MiniHttpServer::handleEcho);

        server.start();

        LOGGER.info(() -> "Servidor corriendo en http://localhost:%d".formatted(PORT));
        LOGGER.info("Endpoints: /  |  /api/time  |  /echo (POST)");
    }

    private static void handleRoot(HttpExchange exchange) throws IOException {
        if (isMethod(exchange, "GET")) {
            methodNotAllowed(exchange, "GET");
            return;
        }

        var html = """
                <html>
                  <head><title>Mini Server</title></head>
                  <body>
                    <h1>Hola desde Java HTTP Server</h1>
                    <p>Ruta: /</p>
                    <p>Prueba <a href="/api/time">/api/time</a></p>
                  </body>
                </html>
                """;

        send(exchange, 200, CT_HTML, html);
    }

    private static void handleTime(HttpExchange exchange) throws IOException {
        if (isMethod(exchange, "GET")) {
            methodNotAllowed(exchange, "GET");
            return;
        }

        var json = """
                {
                  "server": "MiniHttpServer",
                  "time": "%s"
                }
                """.formatted(ZonedDateTime.now());

        send(exchange, 200, CT_JSON, json);
    }

    private static void handleEcho(HttpExchange exchange) throws IOException {
        if (isMethod(exchange, "POST")) {
            methodNotAllowed(exchange, "POST");
            return;
        }

        var body = readRequestBody(exchange);
        var responseJson = """
                {
                  "method": "POST",
                  "received": %s
                }
                """.formatted(toJsonString(body));

        send(exchange, 200, CT_JSON, responseJson);
    }

    @Contract("_, null -> true")
    private static boolean isMethod(@NotNull HttpExchange exchange, String expected) {
        return !exchange.getRequestMethod().equalsIgnoreCase(expected);
    }

    private static void methodNotAllowed(@NotNull HttpExchange exchange, String allow) throws IOException {
        exchange.getResponseHeaders().set("Allow", allow);
        send(exchange, 405, CT_TEXT, "Use %s".formatted(allow));
    }

    private static @NotNull String readRequestBody(@NotNull HttpExchange exchange) throws IOException {
        var bytes = exchange.getRequestBody().readNBytes(MAX_BODY_BYTES + 1);
        if (bytes.length > MAX_BODY_BYTES) {
            send(exchange, 413, CT_TEXT, "Payload too large");
            return "";
        }
        return new String(bytes, UTF8);
    }

    private static void send(
            @NotNull HttpExchange exchange,
            int status,
            String contentType,
            @NotNull String body) throws IOException {

        var bytes = body.getBytes(UTF8);

        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        headers.set("X-Content-Type-Options", "nosniff");

        exchange.sendResponseHeaders(status, bytes.length);

        try (exchange; OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static @NotNull String toJsonString(@NotNull String s) {
        var escaped = s
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
        return "\"%s\"".formatted(escaped);
    }
}
