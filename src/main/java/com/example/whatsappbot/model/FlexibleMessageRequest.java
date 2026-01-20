package com.example.whatsappbot.model;

import lombok.Data;
import java.util.List;

@Data
public class FlexibleMessageRequest {

    // Broadcast support
    private List<String> phoneNumbers;
    private String message;

    // Personalized support
    private List<Personalized> personalized;

    @Data
    public static class Personalized {
        private String phoneNumber;
        private String message;
    }
}
