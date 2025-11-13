package com.example.vault_readerS.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/**
 * Placeholder Vault configuration class.
 *
 * Currently unused because Vault integration (via HTTP or Spring Vault)
 * is commented out in VaultSecretProvider.
 *
 * In production, you may extend this class to:
 *   - Create a VaultTemplate bean (if using Spring Vault)
 *   - Configure OkHttp clients or Vault connection parameters
 *   - Inject tokens or TLS settings
 *
 * For now, it exists to clearly mark where Vault integration belongs.
 */
@Configuration
public class VaultConfig {
    private static final Logger log = LoggerFactory.getLogger(VaultConfig.class);

    public VaultConfig() {
        log.info("VaultConfig loaded (stub mode - no Vault beans configured).");
    }
}

