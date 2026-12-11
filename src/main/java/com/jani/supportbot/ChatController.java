
package com.jani.supportbot;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class ChatController {

    private static final int MAX_REQUESTS_PER_IP = 15;
    private static final int MAX_GLOBAL_REQUESTS = 12;
    private static final long WINDOW_MILLIS = 60_000L;

    private final GeminiService geminiService;

    private final ConcurrentHashMap<String, RequestWindow> requestWindows =
            new ConcurrentHashMap<>();

    private final AtomicLong requestCounter = new AtomicLong();

    private long globalWindowStart = System.currentTimeMillis();
    private int globalRequestCount = 0;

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

    // Retained for existing validation tests.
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

    synchronized boolean isRequestAllowed(String clientIp) {

        long now = System.currentTimeMillis();

        RequestWindow window = requestWindows.get(clientIp);

        boolean ipWindowExpired = window == null
                || now - window.windowStart >= WINDOW_MILLIS;

        boolean globalWindowExpired =
                now - globalWindowStart >= WINDOW_MILLIS;

        if (globalWindowExpired) {
            globalWindowStart = now;
            globalRequestCount = 0;
        }

        if (!ipWindowExpired &&
                window.requestCount >= MAX_REQUESTS_PER_IP) {
            return false;
        }

        if (globalRequestCount >= MAX_GLOBAL_REQUESTS) {
            return false;
        }

        if (ipWindowExpired) {
            requestWindows.put(clientIp, new RequestWindow(now, 1));
        } else {
            window.requestCount++;
        }

        globalRequestCount++;

        if (requestCounter.incrementAndGet() % 256 == 0) {
            requestWindows.entrySet().removeIf(
                    entry -> now - entry.getValue().windowStart
                            >= WINDOW_MILLIS * 2
            );
        }

        return true;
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
