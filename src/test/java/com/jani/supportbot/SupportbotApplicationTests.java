package com.jani.supportbot;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SupportbotApplicationTests {

    private final ChatController controller =
            new ChatController(
                    new GeminiService(
                            new KnowledgeService(new ObjectMapper()),
                            "test-key",
                            "gemini-3.5-flash-lite"
                    )
            );

    @Test
    void emptyMessageShouldBeRejected() {
        String response = controller.chat("");
        assertEquals("Please enter a message.", response);
    }

    @Test
    void nullMessageShouldBeRejected() {
        String response = controller.chat(null);
        assertEquals("Please enter a message.", response);
    }

    @Test
    void longMessageShouldBeRejected() {
        String message = "A".repeat(1001);
        String response = controller.chat(message);

        assertEquals(
                "Your message is too long. Please keep it under 1000 characters.",
                response
        );
    }
}