import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Serves the Sudoku frontend and exposes a /api/solve endpoint backed by SudokuEngine.
 */
public class SudokuWebServer {

    private static final Path FRONTEND_DIR = Paths.get("frontend");

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        HttpServer server;
        try {
            server = HttpServer.create(new InetSocketAddress(port), 0);
        } catch (IOException e) {
            if (e.getMessage() != null && e.getMessage().contains("Address already in use")) {
                System.err.println("Port " + port + " is already in use.");
                System.err.println("Stop the other server or run: java SudokuWebServer <port>");
                System.err.println("Example: java SudokuWebServer 8081");
            }
            throw e;
        }

        server.createContext("/api/solve", new SolveHandler());
        server.createContext("/", new StaticFileHandler());
        server.setExecutor(null);
        server.start();

        System.out.println("Sudoku web app running at http://localhost:" + port);
        System.out.println("Press Ctrl+C to stop the server.");
    }

    private static class SolveHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addCorsHeaders(exchange.getResponseHeaders());

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                exchange.close();
                return;
            }

            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendJson(exchange, 405, GridJson.response("error", "Only POST is supported.", null));
                return;
            }

            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            int[][] grid = GridJson.parseGrid(body);

            if (!SudokuEngine.isValidInitialGrid(grid)) {
                sendJson(exchange, 400, GridJson.response("error", "Invalid puzzle: numbers conflict with Sudoku rules.", null));
                return;
            }

            int[][] workingGrid = SudokuEngine.copyGrid(grid);
            if (SudokuEngine.solve(workingGrid)) {
                sendJson(exchange, 200, GridJson.response("success", "Puzzle solved successfully.", workingGrid));
            } else {
                sendJson(exchange, 200, GridJson.response("error", "No solution exists for this puzzle.", null));
            }
        }
    }

    private static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();
            if ("/".equals(requestPath)) {
                requestPath = "/index.html";
            }

            Path filePath = FRONTEND_DIR.resolve(requestPath.substring(1)).normalize();
            if (!filePath.startsWith(FRONTEND_DIR.normalize()) || !Files.exists(filePath) || Files.isDirectory(filePath)) {
                sendText(exchange, 404, "Not Found", "text/plain; charset=utf-8");
                return;
            }

            String contentType = contentTypeFor(filePath.getFileName().toString());
            byte[] content = Files.readAllBytes(filePath);
            Headers headers = exchange.getResponseHeaders();
            headers.set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream outputStream = exchange.getResponseBody()) {
                outputStream.write(content);
            }
        }
    }

    private static void sendJson(HttpExchange exchange, int statusCode, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private static void sendText(HttpExchange exchange, int statusCode, String body, String contentType) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream outputStream = exchange.getResponseBody()) {
            outputStream.write(bytes);
        }
    }

    private static void addCorsHeaders(Headers headers) {
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "POST, OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type");
    }

    private static String contentTypeFor(String fileName) {
        if (fileName.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        if (fileName.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (fileName.endsWith(".js")) {
            return "application/javascript; charset=utf-8";
        }
        return "application/octet-stream";
    }
}
