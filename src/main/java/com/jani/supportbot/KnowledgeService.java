
package com.jani.supportbot;

import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class KnowledgeService {

    private final ObjectMapper objectMapper;

    public KnowledgeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String getKnowledge() {
        try {
            Map<?, ?> knowledge = loadKnowledge();
            return objectMapper.writeValueAsString(knowledge);
        } catch (Exception e) {
            return "Knowledge information is currently unavailable.";
        }
    }

    public String getPriceReplyIfKnown(String question) {

        if (question == null || !isPriceQuestion(question)) {
            return null;
        }

        try {
            Map<?, ?> knowledge = loadKnowledge();

            Object menuObject = knowledge.get("menu");

            if (!(menuObject instanceof List<?> menu)) {
                return null;
            }

            String normalizedQuestion =
                    question.toLowerCase(Locale.ROOT);

            Map<?, ?> matchedItem = null;
            int longestMatch = 0;

            for (Object entry : menu) {

                if (!(entry instanceof Map<?, ?> item)) {
                    continue;
                }

                Object nameObject = item.get("item");

                if (!(nameObject instanceof String name)) {
                    continue;
                }

                String normalizedName =
                        name.toLowerCase(Locale.ROOT);

                if (normalizedQuestion.contains(normalizedName)
                        && normalizedName.length() > longestMatch) {

                    matchedItem = item;
                    longestMatch = normalizedName.length();
                }
            }

            if (matchedItem == null
                    || matchedItem.get("price") != null) {
                return null;
            }

            String itemName = (String) matchedItem.get("item");

            Map<?, ?> contact =
                    knowledge.get("contact") instanceof Map<?, ?> c
                            ? c : Map.of();

            String phone = contact.get("phone") instanceof String p
                    ? p.replaceFirst(
                            "^021(\\d{3})(\\d{3})(\\d{3})$",
                            "021-$1-$2-$3")
                    : null;

            String reply =
                    "The exact price of " + itemName
                    + " is currently unknown in our records. "
                    + "Its current price and availability have not been verified.";

            if (phone != null && !phone.isBlank()) {
                reply += " Please contact Jani Biryani at "
                        + phone + " for the latest information.";
            }

            return reply;

        } catch (Exception e) {
            return null;
        }
    }

    private boolean isPriceQuestion(String question) {

        String text = question.toLowerCase(Locale.ROOT);

        return text.matches(
                "(?s).*\\b(price|prices|cost|rate|qeemat|daam|kitna|kitne|kitni|kitnay)\\b.*"
        ) || text.contains("how much");
    }

    private Map<?, ?> loadKnowledge() throws Exception {

        ClassPathResource resource =
                new ClassPathResource("knowledge/jani-info.json");

        try (InputStream input = resource.getInputStream()) {
            return objectMapper.readValue(input, Map.class);
        }
    }
}
