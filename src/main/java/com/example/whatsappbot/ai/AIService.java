package com.example.whatsappbot.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.*;

import com.example.whatsappbot.config.BotConfigProperties;

@Slf4j
@Service
public class AIService {

    private final BotConfigProperties config;
    private final RestTemplate restTemplate = new RestTemplate();

    public AIService(BotConfigProperties config) {
        this.config = config;
        log.info("AIService initialized using Groq REST API");
    }

    public String getReply(String input) {

        log.info("Calling Groq API for AI response");

        String url = config.getGroq().getEndpoint();
        String apiKey = config.getGroq().getApiKey();
        String model = config.getGroq().getModel();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);

        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(Map.of("role", "user", "content", input));

        body.put("messages", messages);

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> response =
                    restTemplate.exchange(url, HttpMethod.POST, request, Map.class);

            List choices = (List) response.getBody().get("choices");
            Map msg = (Map) ((Map) choices.get(0)).get("message");

            return msg.get("content").toString();

        } catch (Exception ex) {
            log.error("Groq API call failed", ex);
            return "AI service unavailable.";
        }
    }
}
