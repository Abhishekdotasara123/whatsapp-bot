package com.example.whatsappbot.staticreply;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service to provide static replies loaded from JSON file.
 */
@Service
public class StaticReplyService {

    private final Map<String, String> replies;

    public StaticReplyService(ObjectMapper objectMapper) {
        try (InputStream is = new ClassPathResource("static-replies.json").getInputStream()) {
            this.replies = objectMapper.readValue(is, new TypeReference<Map<String, String>>() {});
        } catch (IOException e) {
            throw new RuntimeException("Failed to load static replies", e);
        }
    }

    /**
     * Find a static reply based on keywords in the input.
     */
    public String getReply(String input) {
        String lower = input.toLowerCase();
        for (String key : replies.keySet()) {
            if (lower.contains(key.toLowerCase())) {
                return replies.get(key);
            }
        }
        return "Sorry, I did not understand that.";
    }
}
