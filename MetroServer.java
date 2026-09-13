package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;

/**
 * MetroServer.java
 * ─────────────────────────────────────────────────────────────────────────────
 * Lightweight HTTP server that exposes the Delhi Metro graph logic as a
 * simple REST-style API, using only Java's built-in HttpServer class
 * (com.sun.net.httpserver) — no external framework needed.
 *
 * Endpoints:
 *   GET  /          → serves frontend/index.html (static hosting)
 *   POST /api/metro → runs the graph algorithm and returns plain-text result
 *
 * Request body (POST /api/metro):
 *   { "src": "StationName~LineCode", "dst": "StationName~LineCode",
 *     "mode": "distance" | "time" | "path_distance" | "path_time" }
 *
 * Response: plain text report
 *
 * To run:
 *   javac -d out Graph_M.java Heap.java server/MetroServer.java
 *   java -cp out server.MetroServer
 *   Then open http://localhost:8080 in a browser.
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class MetroServer {

    private static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Route: static frontend
        server.createContext("/", new StaticHandler());

        // Route: metro API
        server.createContext("/api/metro", new MetroHandler());

        server.setExecutor(null); // default executor
        server.start();

        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║   Delhi Metro Server started on port " + PORT + "  ║");
        System.out.println("║   Open http://localhost:" + PORT + " in browser  ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  MetroHandler – handles POST /api/metro
    // ─────────────────────────────────────────────────────────────────────────
    static class MetroHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Allow cross-origin requests so the frontend can call this from any port
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String err = "Only POST /api/metro is supported.";
                exchange.sendResponseHeaders(405, err.length());
                exchange.getResponseBody().write(err.getBytes());
                exchange.getResponseBody().close();
                return;
            }

            // Read the raw request body
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes()).trim();

            // Simple JSON field extraction (no external JSON library needed)
            String src  = extractField(body, "src");
            String dst  = extractField(body, "dst");
            String mode = extractField(body, "mode");

            // Build a fresh graph per request (thread-safe, no shared state)
            Graph_M g = new Graph_M();
            Graph_M.Create_Metro_Map(g);

            String response;

            // Route to the correct algorithm based on mode
            try {
                switch (mode.toLowerCase()) {

                    case "distance":
                        int dist = g.dijkstra(src, dst, false);
                        response = "Shortest Distance: " + dist + " KM";
                        break;

                    case "time":
                        int timeSec = g.dijkstra(src, dst, true);
                        response = String.format("Shortest Time: %.1f Minutes", timeSec / 60.0);
                        break;

                    case "path_distance":
                        String dPath = g.Get_Minimum_Distance(src, dst);
                        ArrayList<String> dSteps = g.get_Interchanges(dPath);
                        StringBuilder dReport = new StringBuilder();
                        dReport.append("SOURCE      : ").append(src.split("~")[0]).append("\n");
                        dReport.append("DESTINATION : ").append(dst.split("~")[0]).append("\n\n");
                        dReport.append("ROUTE (Distance-wise):\n");
                        for (String step : dSteps) {
                            dReport.append("  ").append(step).append("\n");
                        }
                        response = dReport.toString();
                        break;

                    case "path_time":
                        String tPath = g.Get_Minimum_Time(src, dst);
                        ArrayList<String> tSteps = g.get_Interchanges(tPath);
                        StringBuilder tReport = new StringBuilder();
                        tReport.append("SOURCE      : ").append(src.split("~")[0]).append("\n");
                        tReport.append("DESTINATION : ").append(dst.split("~")[0]).append("\n\n");
                        tReport.append("ROUTE (Time-wise):\n");
                        for (String step : tSteps) {
                            tReport.append("  ").append(step).append("\n");
                        }
                        response = tReport.toString();
                        break;

                    default:
                        response = "Unknown mode: " + mode
                            + ". Use: distance | time | path_distance | path_time";
                }
            } catch (Exception e) {
                response = "Error processing request: " + e.getMessage();
            }

            // Send the plain-text response
            byte[] bytes = response.getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }

        /**
         * Minimal JSON field extractor.
         * Extracts the value of a string field from a simple flat JSON object.
         * e.g. extractField("{\"src\":\"Rajiv Chowk~BY\"}", "src")
         *      returns "Rajiv Chowk~BY"
         */
        private String extractField(String json, String field) {
            String key = "\"" + field + "\"";
            int ki = json.indexOf(key);
            if (ki < 0) return "";
            int colon = json.indexOf(':', ki + key.length());
            if (colon < 0) return "";
            int q1 = json.indexOf('"', colon + 1);
            if (q1 < 0) return "";
            int q2 = json.indexOf('"', q1 + 1);
            if (q2 < 0) return "";
            return json.substring(q1 + 1, q2);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  StaticHandler – serves frontend/index.html for GET /
    // ─────────────────────────────────────────────────────────────────────────
    static class StaticHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();

            // Default to index.html for root path
            if (path.equals("/") || path.isEmpty()) {
                path = "/index.html";
            }

            File file = new File("frontend" + path);

            if (!file.exists() || file.isDirectory()) {
                String msg = "404 - File not found: " + path;
                exchange.sendResponseHeaders(404, msg.length());
                exchange.getResponseBody().write(msg.getBytes());
                exchange.getResponseBody().close();
                return;
            }

            // Detect content type
            String contentType = "text/plain";
            if (path.endsWith(".html")) contentType = "text/html; charset=UTF-8";
            else if (path.endsWith(".css")) contentType = "text/css";
            else if (path.endsWith(".js"))  contentType = "application/javascript";
            else if (path.endsWith(".png")) contentType = "image/png";
            else if (path.endsWith(".ico")) contentType = "image/x-icon";

            byte[] bytes = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.getResponseBody().close();
        }
    }
}
