package com.jani.supportbot;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class ChatController {

    private static final int MAX_REQUESTS = 15;
    private static final long WINDOW_MILLIS = 60_000L;

    private final GeminiService geminiService;

    private final ConcurrentHashMap<String, RequestWindow> requestWindows =
            new ConcurrentHashMap<>();

    private final AtomicLong requestCounter = new AtomicLong();

    public ChatController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<String> handleChat(
            @RequestBody(required = false) String message,
            HttpServletRequest request) {

        String validationError = validateMessage(message);

        if (validationError != null) {
            return ResponseEntity.badRequest().body(validationError);
        }

        String clientIp = getClientIp(request);

        if (!isRequestAllowed(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body("Too many messages. Please wait a minute before trying again.");
        }

        return ResponseEntity.ok(geminiService.getReply(message.trim()));
    }

    // Retained for existing unit tests.
    public String chat(String message) {
        String validationError = validateMessage(message);

        if (validationError != null) {
            return validationError;
        }

        return geminiService.getReply(message.trim());
    }

    private String validateMessage(String message) {

        if (message == null || message.trim().isEmpty()) {
            return "Please enter a message.";
        }

        if (message.length() > 1000) {
            return "Your message is too long. Please keep it under 1000 characters.";
        }

        return null;
    }

    private String getClientIp(HttpServletRequest request) {

        String clientIp = request.getHeader("CF-Connecting-IP");

        if (clientIp != null && !clientIp.isBlank()) {
            return clientIp.trim();
        }

        return request.getRemoteAddr();
    }

    boolean isRequestAllowed(String clientIp) {

        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean(false);

        requestWindows.compute(clientIp, (ip, window) -> {

            if (window == null ||
                    now - window.windowStart >= WINDOW_MILLIS) {

                allowed.set(true);
                return new RequestWindow(now, 1);
            }

            if (window.requestCount < MAX_REQUESTS) {
                window.requestCount++;
                allowed.set(true);
            }

            return window;
        });

        if (requestCounter.incrementAndGet() % 256 == 0) {
            requestWindows.entrySet().removeIf(
                    entry -> now - entry.getValue().windowStart
                            >= WINDOW_MILLIS * 2
            );
        }

        return allowed.get();
    }

    private static class RequestWindow {

        private final long windowStart;
        private int requestCount;

        private RequestWindow(long windowStart, int requestCount) {
            this.windowStart = windowStart;
            this.requestCount = requestCount;
        }
    }
}