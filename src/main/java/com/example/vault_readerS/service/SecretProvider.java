package com.example.vault_readerS.service;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Simple contract for secret providers used by the Vault Reader project.
 */
public interface SecretProvider {

    /**
     * Get a single secret value by key.
     */
    Optional<String> getSecret(String key);

    /**
     * Get all secrets as a map of key -> value.
     */
    Map<String, String> getAllSecrets();

    /**
     * Safe fallback provider for when no provider bean is available.
     */
    static SecretProvider emptyProvider() {
        return new SecretProvider() {
            @Override
            public Optional<String> getSecret(String key) {
                return Optional.empty();
            }

            @Override
            public Map<String, String> getAllSecrets() {
                return Collections.emptyMap();
            }
        };
    }
}

