
package com.jani.supportbot;

import org.springframework.stereotype.Service;
import org.springframework.core.io.ClassPathResource;
import java.nio.charset.StandardCharsets;
import java.io.InputStream;

@Service
public class KnowledgeService {

    public String getKnowledge() {

        try {
            ClassPathResource resource =
                new ClassPathResource("knowledge/jani-info.json");

            try (InputStream input = resource.getInputStream()) {
                return new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
                );
            }

        } catch (Exception e) {
            return "Knowledge information is currently unavailable.";
        }
    }
}
