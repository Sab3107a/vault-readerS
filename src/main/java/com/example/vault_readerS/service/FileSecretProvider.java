package com.example.vault_readerS.service;

import com.example.vault_readerS.config.ReaderProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component("file")
public class FileSecretProvider implements SecretProvider {

    private static final Logger log = LoggerFactory.getLogger(FileSecretProvider.class);
    private final Map<String, String> secrets;

    public FileSecretProvider(ReaderProperties props) {
        String path = (props != null) ? props.resolvedFilePath() : "classpath:secrets.json";
        this.secrets = loadSecrets(path);
        log.info("FileSecretProvider loaded {} secrets from {}", secrets.size(), path);
    }

    private Map<String, String> loadSecrets(String configuredPath) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, Object> raw;

            if (configuredPath.startsWith("classpath:")) {
                String cp = configuredPath.substring(10);
                ClassPathResource resource = new ClassPathResource(cp);
                if (!resource.exists()) {
                    log.warn("Secrets file not found in classpath: {}", cp);
                    return Collections.emptyMap();
                }
                try (InputStream is = resource.getInputStream()) {
                    raw = mapper.readValue(is, new TypeReference<Map<String, Object>>() {});
                }
            } else {
                File file = new File(configuredPath);
                if (!file.exists() || !file.isFile()) {
                    log.warn("Secrets file not found: {}", configuredPath);
                    return Collections.emptyMap();
                }
                raw = mapper.readValue(file, new TypeReference<Map<String, Object>>() {});
            }

            Map<String, String> converted = new HashMap<>();
            raw.forEach((k, v) -> converted.put(k, v == null ? null : v.toString()));
            return Collections.unmodifiableMap(converted);

        } catch (Exception ex) {
            log.warn("Error loading secrets from {} : {}", configuredPath, ex.getMessage());
            return Collections.emptyMap();
        }
    }

    @Override
    public Optional<String> getSecret(String key) {
        if (key == null || key.isBlank()) return Optional.empty();
        return Optional.ofNullable(secrets.get(key));
    }

    @Override
    public Map<String, String> getAllSecrets() {
        return secrets;
    }
}
