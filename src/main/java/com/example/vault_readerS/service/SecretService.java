package com.example.vault_readerS.service;

import com.example.vault_readerS.config.ReaderProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class SecretService {

    private static final Logger log = LoggerFactory.getLogger(SecretService.class);

    private final SecretProvider provider;

    public SecretService(ApplicationContext ctx, ReaderProperties props) {

        String providerName = (props.getProvider() != null)
                ? props.getProvider().trim().toLowerCase()
                : "file";

        SecretProvider selected;

        try {
            selected = (SecretProvider) ctx.getBean(providerName);
            log.info("Using SecretProvider bean: {}", providerName);
        } catch (Exception e) {
            selected = SecretProvider.emptyProvider();
            log.warn("Invalid provider '{}', using EMPTY provider", providerName);
        }

        this.provider = selected;
    }

    public Optional<String> getSecret(String key) {
        return provider.getSecret(key);
    }

    public Map<String, String> getAllSecrets() {
        return provider.getAllSecrets();
    }
}
