package com.example.whatsappbot.model;

import lombok.Data;

/**
 * Model for incoming WhatsApp webhook data (Twilio parameters).
 */
@Data
public class WhatsAppRequest {
    private String ProfileName; // sender's WhatsApp profile name
    private String WaId;        // sender's phone number (WhatsApp ID)
    private String Body;        // message text
    // Additional fields (e.g. Forwarded, Latitude) can be added as needed
}
