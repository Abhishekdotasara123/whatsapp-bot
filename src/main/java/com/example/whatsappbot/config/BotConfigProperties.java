package com.example.whatsappbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import lombok.Data;

/**
 * Configuration properties for the WhatsApp bot, loaded from JSON.
 */
@Data
@Configuration
@PropertySource(value = "classpath:application.json", factory = JsonPropertySourceFactory.class)
@ConfigurationProperties(prefix = "whatsapp-bot")
public class BotConfigProperties {
    private String mode; // "ai" or "static"

    private Groq groq = new Groq();
    private Twilio twilio = new Twilio();

    @Data
    public static class Groq {
        private String endpoint;
        private String model;
        private String apiKey;
    }
    @Data
    public static class Twilio {
        private String accountSid;
        private String authToken;
        private String whatsappNumber;
    }

}

