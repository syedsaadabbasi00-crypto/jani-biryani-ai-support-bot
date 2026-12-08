
package com.jani.supportbot;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final GeminiService geminiService;

    public ChatController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody(required = false) String message) {

        if (message == null || message.trim().isEmpty()) {
            return "Please enter a message.";
        }

        if (message.length() > 1000) {
            return "Your message is too long. Please keep it under 1000 characters.";
        }

        return geminiService.getReply(message.trim());
    }
}
