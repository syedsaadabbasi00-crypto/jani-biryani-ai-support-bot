
package com.jani.supportbot;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupportbotApplicationTests {

    private ChatController createController() {
        return new ChatController(
                new GeminiService(
                        new KnowledgeService(new ObjectMapper()),
                        "test-key",
                        "gemini-3.5-flash-lite"
                )
        );
    }

    @Test
    void emptyMessageShouldBeRejected() {
        assertEquals(
                "Please enter a message.",
                createController().chat("")
        );
    }

    @Test
    void nullMessageShouldBeRejected() {
        assertEquals(
                "Please enter a message.",
                createController().chat(null)
        );
    }

    @Test
    void longMessageShouldBeRejected() {
        String message = "A".repeat(1001);

        assertEquals(
                "Your message is too long. Please keep it under 1000 characters.",
                createController().chat(message)
        );
    }

    @Test
    void first15RequestsShouldBeAllowedAnd16thRejected() {
        ChatController controller = createController();

        for (int i = 1; i <= 15; i++) {
            assertTrue(controller.isRequestAllowed("192.168.1.1"));
        }

        assertFalse(controller.isRequestAllowed("192.168.1.1"));
    }

    @Test
    void differentIPsShouldHaveSeparateLimits() {
        ChatController controller = createController();

        for (int i = 0; i < 15; i++) {
            assertTrue(controller.isRequestAllowed("192.168.1.1"));
        }

        assertFalse(controller.isRequestAllowed("192.168.1.1"));
        assertTrue(controller.isRequestAllowed("192.168.1.2"));
    }
}
