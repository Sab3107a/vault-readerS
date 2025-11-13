package com.example.vault_readerS.service;

import com.example.vault_readerS.config.ReaderProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Component("vault")
public class VaultSecretProvider implements SecretProvider {

    private static final Logger log = LoggerFactory.getLogger(VaultSecretProvider.class);

    private final ReaderProperties props;

    public VaultSecretProvider(ReaderProperties props) {
        this.props = props;
        log.info("VaultSecretProvider running in STUB mode (Vault calls commented out).");
    }

    @Override
    public Optional<String> getSecret(String key) {
        // REAL IMPLEMENTATION COMMENTED OUT
        return Optional.empty();
    }

    @Override
    public Map<String, String> getAllSecrets() {
        // REAL IMPLEMENTATION COMMENTED OUT
        return Collections.emptyMap();
    }
}
