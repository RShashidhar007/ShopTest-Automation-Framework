package com.shoptest.demo;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Objects;

public final class DemoServer implements AutoCloseable {
    private final HttpServer server;

    public DemoServer() throws IOException {
        byte[] html;
        try (var input = DemoServer.class.getResourceAsStream("/demo/index.html")) {
            html = Objects.requireNonNull(input, "Missing demo/index.html").readAllBytes();
        }
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
                exchange.getResponseHeaders().add("Cache-Control", "no-store");
                exchange.sendResponseHeaders(200, html.length);
                exchange.getResponseBody().write(html);
            }
        });
        server.start();
    }

    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/";
    }

    /** Run the same fixture manually with the JDK alone. */
    public static void main(String[] args) throws IOException {
        try (var demo = new DemoServer()) {
            System.out.println("Open " + demo.url() + " in your browser. Press Enter to stop the demo.");
            System.in.read();
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
