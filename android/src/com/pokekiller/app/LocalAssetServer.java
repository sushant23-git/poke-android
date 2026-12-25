package com.pokekiller.app;

import android.content.res.AssetManager;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight loopback HTTP server serving bundled APK assets/www/ over 127.0.0.1.
 * Provides a genuine W3C Secure Context so WebGPU (navigator.gpu), ES modules,
 * and fetch('./assets/models/*.glb') work 100% offline inside Android WebView!
 */
public class LocalAssetServer {
    private final AssetManager assets;
    private final String rootFolder;
    private ServerSocket serverSocket;
    private ExecutorService pool;
    private volatile boolean running;
    private int port;

    public LocalAssetServer(AssetManager assets, String rootFolder) {
        this.assets = assets;
        this.rootFolder = rootFolder;
    }

    public int start() throws IOException {
        serverSocket = new ServerSocket(0, 32, InetAddress.getByName("127.0.0.1"));
        port = serverSocket.getLocalPort();
        running = true;
        pool = Executors.newCachedThreadPool();

        Thread acceptThread = new Thread(() -> {
            while (running) {
                try {
                    Socket client = serverSocket.accept();
                    pool.execute(() -> handleClient(client));
                } catch (IOException e) {
                    if (running) {
                        // ignore transient accept errors while running
                    }
                }
            }
        }, "PokeKillerAssetServer");
        acceptThread.setDaemon(true);
        acceptThread.start();
        return port;
    }

    public void stop() {
        running = false;
        try {
            if (serverSocket != null) serverSocket.close();
        } catch (IOException ignored) {}
        if (pool != null) pool.shutdownNow();
    }

    public int getPort() {
        return port;
    }

    private void handleClient(Socket socket) {
        try (Socket s = socket;
             BufferedReader reader = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             OutputStream out = s.getOutputStream()) {

            String requestLine = reader.readLine();
            if (requestLine == null || requestLine.isEmpty()) return;

            // Drain headers
            String line;
            while ((line = reader.readLine()) != null && !line.isEmpty()) {
                // ignore
            }

            String[] parts = requestLine.split(" ");
            if (parts.length < 2) return;
            String method = parts[0];
            String rawPath = parts[1];

            int qIdx = rawPath.indexOf('?');
            if (qIdx >= 0) rawPath = rawPath.substring(0, qIdx);
            rawPath = URLDecoder.decode(rawPath, "UTF-8");

            if (rawPath.equals("/") || rawPath.isEmpty()) {
                rawPath = "/index.html";
            }
            // Prevent path traversal
            rawPath = rawPath.replace("\\", "/");
            while (rawPath.contains("..")) {
                rawPath = rawPath.replace("..", "");
            }
            while (rawPath.startsWith("/")) {
                rawPath = rawPath.substring(1);
            }

            String assetPath = rootFolder + "/" + rawPath;
            byte[] body;
            try (InputStream is = assets.open(assetPath)) {
                body = readAllBytes(is);
            } catch (IOException notFound) {
                byte[] msg = "404 Not Found".getBytes(StandardCharsets.UTF_8);
                String hdr = "HTTP/1.1 404 Not Found\r\n" +
                        "Content-Type: text/plain\r\n" +
                        "Content-Length: " + msg.length + "\r\n" +
                        "Connection: close\r\n\r\n";
                out.write(hdr.getBytes(StandardCharsets.UTF_8));
                if (!"HEAD".equalsIgnoreCase(method)) out.write(msg);
                out.flush();
                return;
            }

            String mime = mimeType(rawPath);
            String hdr = "HTTP/1.1 200 OK\r\n" +
                    "Content-Type: " + mime + "\r\n" +
                    "Content-Length: " + body.length + "\r\n" +
                    "Cache-Control: public, max-age=3600\r\n" +
                    "Access-Control-Allow-Origin: *\r\n" +
                    "Connection: close\r\n\r\n";
            out.write(hdr.getBytes(StandardCharsets.UTF_8));
            if (!"HEAD".equalsIgnoreCase(method)) {
                out.write(body);
            }
            out.flush();
        } catch (IOException ignored) {
        }
    }

    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[16384];
        int n;
        while ((n = is.read(buf)) != -1) {
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }

    private static String mimeType(String path) {
        String lower = path.toLowerCase();
        if (lower.endsWith(".html") || lower.endsWith(".htm")) return "text/html; charset=utf-8";
        if (lower.endsWith(".js") || lower.endsWith(".mjs")) return "text/javascript; charset=utf-8";
        if (lower.endsWith(".css")) return "text/css; charset=utf-8";
        if (lower.endsWith(".json") || lower.endsWith(".webmanifest")) return "application/json; charset=utf-8";
        if (lower.endsWith(".glb")) return "model/gltf-binary";
        if (lower.endsWith(".gltf")) return "model/gltf+json";
        if (lower.endsWith(".png")) return "image/png";
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg")) return "image/jpeg";
        if (lower.endsWith(".webp")) return "image/webp";
        if (lower.endsWith(".svg")) return "image/svg+xml";
        if (lower.endsWith(".wasm")) return "application/wasm";
        return "application/octet-stream";
    }
}
