package com.example.whatsappbot.config;

import lombok.extern.slf4j.Slf4j;
import java.io.IOException;
import java.util.Map;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.PropertySourceFactory;
import org.springframework.core.io.support.EncodedResource;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Factory to load JSON files as Spring property sources.
 */
@Slf4j
public class JsonPropertySourceFactory implements PropertySourceFactory {

    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {

        String filename = resource.getResource().getFilename();
        log.info("Loading JSON configuration file: {}", filename);

        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> map = mapper.readValue(resource.getInputStream(), Map.class);

            log.debug("Successfully parsed JSON properties from file: {}", filename);
            log.debug("Total properties loaded: {}", map.size());

            return new MapPropertySource(filename, map);

        } catch (Exception ex) {
            log.error("Failed to load JSON property source from file: {}", filename, ex);
            throw new IOException("Unable to load JSON config: " + filename, ex);
        }
    }
}
