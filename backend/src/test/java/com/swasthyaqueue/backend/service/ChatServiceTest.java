package com.swasthyaqueue.backend.service;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.sun.net.httpserver.HttpServer;
import com.swasthyaqueue.backend.client.OcrClient;

//Uses the real OcrClient against a small fake Python service, so the URL and JSON are checked too.
class ChatServiceTest {

    private final AtomicReference<String> received = new AtomicReference<>();
    private HttpServer pythonService;
    private ChatService chatService;

    @BeforeEach
    void startFakePythonService() throws IOException {
        pythonService = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        pythonService.createContext("/chat", exchange -> {
            received.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] body = "{\"reply\":\"5 patients are waiting\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        pythonService.start();

        chatService = new ChatService();
        ReflectionTestUtils.setField(chatService, "ocrClient",
                new OcrClient("http://127.0.0.1:" + pythonService.getAddress().getPort()));
    }

    @AfterEach
    void stopFakePythonService() {
        pythonService.stop(0);
    }

    @Test
    void message_isForwarded_andReplyReturned() {
        Map<String, Object> result = chatService.reply(" How long is the wait? ");

        assertEquals("5 patients are waiting", result.get("reply"));
        assertEquals("{\"message\":\"How long is the wait?\"}", received.get());
    }

    @Test
    void blankOrTooLongMessage_isRejectedWithoutCallingTheLlm() {
        for (String bad : new String[] { null, "  ", "a".repeat(ChatService.MAX_MESSAGE_LENGTH + 1) }) {
            ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> chatService.reply(bad));
            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        }
        assertNull(received.get());
    }

    @Test
    void pythonServiceDown_givesClearError() {
        pythonService.stop(0);

        assertThrows(IllegalStateException.class, () -> chatService.reply("hello"));
    }
}
