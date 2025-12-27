package com.devops;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class SystemInfo {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // API Context
        server.createContext("/api/info", new InfoHandler());

        // Static File Context
        server.createContext("/", new StaticHandler());

        server.setExecutor(null); // creates a default executor
        System.out.println("=== Maven Java Web Server Starting ===");
        System.out.println("Server started on port " + port);
        server.start();
    }

    public static boolean isWorking() {
        return true;
    }

    static class InfoHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            // Gather System Info
            String os = System.getProperty("os.name");
            String user = System.getProperty("user.name");
            String javaVer = System.getProperty("java.version");
            int cores = Runtime.getRuntime().availableProcessors();

            // Use OperatingSystemMXBean for Physical Memory
            com.sun.management.OperatingSystemMXBean osBean = (com.sun.management.OperatingSystemMXBean) java.lang.management.ManagementFactory
                    .getOperatingSystemMXBean();
            long freeMem = osBean.getFreePhysicalMemorySize();
            long totalMem = osBean.getTotalPhysicalMemorySize();

            // Construct JSON manually (Zero-dependency)
            String jsonResponse = String.format(
                    "{\"os\": \"%s\", \"user\": \"%s\", \"javaVersion\": \"%s\", \"cores\": %d, \"freeMemory\": %d, \"totalMemory\": %d}",
                    os, user, javaVer, cores, freeMem, totalMem);

            t.getResponseHeaders().add("Content-Type", "application/json");
            byte[] response = jsonResponse.getBytes(StandardCharsets.UTF_8);
            t.sendResponseHeaders(200, response.length);
            OutputStream osStream = t.getResponseBody();
            osStream.write(response);
            osStream.close();
        }
    }

    static class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange t) throws IOException {
            String path = t.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }

            // Simple security check to prevent directory traversal
            if (path.contains("..")) {
                String response = "403 Forbidden";
                t.sendResponseHeaders(403, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            // Try to load from resources/static
            InputStream is = getClass().getResourceAsStream("/static" + path);

            if (is == null) {
                // 404
                String response = "404 Not Found: " + path;
                t.sendResponseHeaders(404, response.length());
                OutputStream os = t.getResponseBody();
                os.write(response.getBytes());
                os.close();
            } else {
                // Determine Content Type
                String contentType = "text/plain";
                if (path.endsWith(".html"))
                    contentType = "text/html";
                else if (path.endsWith(".css"))
                    contentType = "text/css";
                else if (path.endsWith(".js"))
                    contentType = "application/javascript";

                t.getResponseHeaders().add("Content-Type", contentType);
                t.sendResponseHeaders(200, 0); // 0 means chunked encoding or calculate length if possible, but for
                                               // stream we often use 0 or read all bytes first.

                // For simplicity reading all bytes (small files)
                // Better approach for large files is copying streams, but this is fine for this
                // demo
                // Let's use copying stream approach
                OutputStream os = t.getResponseBody();
                byte[] buffer = new byte[1024];
                int count;
                while ((count = is.read(buffer)) != -1) {
                    os.write(buffer, 0, count);
                }
                is.close();
                os.close();
            }
        }
    }
}
