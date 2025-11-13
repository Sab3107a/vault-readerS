package com.example.vault_readerS.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueResponse;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component("aws")
public class AwsSecretProvider implements SecretProvider {

    private static final Logger log = LoggerFactory.getLogger(AwsSecretProvider.class);
    private final SecretsManagerClient client;
    private final ObjectMapper mapper = new ObjectMapper();

    public AwsSecretProvider(@Nullable SecretsManagerClient client) {
        this.client = client;
        if (this.client == null) {
            log.info("AwsSecretProvider initialized in stub mode (no SecretsManagerClient).");
        } else {
            log.info("AwsSecretProvider initialized with SecretsManagerClient.");
        }
    }

    @Override
    public Optional<String> getSecret(String key) {
        if (key == null || key.isBlank()) {
            log.debug("AwsSecretProvider.getSecret called with empty key");
            return Optional.empty();
        }
        if (client == null) {
            log.debug("AWS client not configured - returning empty for secretId={}", key);
            return Optional.empty();
        }

        try {
            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(key)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            if (response == null) {
                log.warn("No response from AWS Secrets Manager for secretId={}", key);
                return Optional.empty();
            }

            String secretString = response.secretString();
            if (secretString != null && !secretString.isBlank()) {
                return Optional.of(secretString);
            }

            SdkBytes binary = response.secretBinary();
            if (binary != null) {
                String decoded = new String(binary.asByteArray(), StandardCharsets.UTF_8);
                return Optional.of(decoded);
            }

            log.warn("Empty secret returned for secretId={}", key);
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Failed to fetch secret '{}' from AWS Secrets Manager: {}", key, e.getMessage());
            log.debug("Stack trace:", e);
            return Optional.empty();
        }
    }

    @Override
    public Map<String, String> getAllSecrets() {
        // Listing all secrets is not implemented here.
        return Collections.emptyMap();
    }
}
