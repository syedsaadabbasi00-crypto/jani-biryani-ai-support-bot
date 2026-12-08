
package com.jani.supportbot;

import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.ObjectMapper;

import java.io.InputStream;
import java.util.Map;

@Service
public class KnowledgeService {

    private final ObjectMapper objectMapper;

    public KnowledgeService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String getKnowledge() {

        try {
            ClassPathResource resource =
                    new ClassPathResource("knowledge/jani-info.json");

            try (InputStream input = resource.getInputStream()) {

                Map<?, ?> knowledge =
                        objectMapper.readValue(input, Map.class);

                return objectMapper.writeValueAsString(knowledge);
            }

        } catch (Exception e) {
            return "Knowledge information is currently unavailable.";
        }
    }
}

