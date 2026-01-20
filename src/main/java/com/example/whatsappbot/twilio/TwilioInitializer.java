package com.example.whatsappbot.twilio;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import com.twilio.Twilio;
import com.example.whatsappbot.config.BotConfigProperties;

/**
 * Initialize Twilio once on startup with credentials.
 */
@Slf4j
@Component
public class TwilioInitializer implements ApplicationRunner {

    private final BotConfigProperties config;

    public TwilioInitializer(BotConfigProperties config) {
        log.info("Initializing TwilioInitializer bean");
        this.config = config;
    }

    @Override
    public void run(ApplicationArguments args) {

        log.info("Starting Twilio SDK initialization");

        String accountSid = config.getTwilio().getAccountSid();
        String authToken = config.getTwilio().getAuthToken();

        if (accountSid == null || accountSid.isBlank()) {
            log.error("Twilio Account SID is missing. Cannot initialize Twilio.");
            return;
        }

        if (authToken == null || authToken.isBlank()) {
            log.error("Twilio Auth Token is missing. Cannot initialize Twilio.");
            return;
        }

        log.debug("Loaded Twilio Account SID: {}", mask(accountSid));
        log.debug("Loaded Twilio Auth Token: {}", mask(authToken));

        try {
            Twilio.init(accountSid, authToken);
            log.info("Twilio SDK initialized successfully");

        } catch (Exception ex) {
            log.error("Failed to initialize Twilio SDK", ex);
        }
    }

    /** Mask secrets for safe logging */
    private String mask(String value) {
        if (value.length() <= 6) return "******";
        return value.substring(0, 3) + "****" + value.substring(value.length() - 3);
    }
}
