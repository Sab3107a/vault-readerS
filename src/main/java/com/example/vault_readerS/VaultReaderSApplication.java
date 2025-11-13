package com.example.vault_readerS;

import com.example.vault_readerS.config.ReaderProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * Entry point for the Vault Reader Service.
 *
 * This application provides a unified way to fetch secrets from
 * multiple sources — File, AWS Secrets Manager, or HashiCorp Vault —
 * depending on configuration.
 *
 * Example usage:
 *   GET http://localhost:8080/api/v1/secrets
 *   GET http://localhost:8080/api/v1/secrets/db-password
 */
@SpringBootApplication
public class VaultReaderSApplication {

    private static final Logger log = LoggerFactory.getLogger(VaultReaderSApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(VaultReaderSApplication.class, args);
    }

    /**
     * Print startup information after Spring context loads.
     * Shows which secret provider is active and where configuration was loaded from.
     */
    @Bean
    public CommandLineRunner onStartup(ReaderProperties props) {
        return args -> {
            log.info("==========================================================");
            log.info("🚀 Vault Reader Service started successfully!");
            log.info("🗝️  Active Secret Provider: {}", props.getProvider());
            log.info("📂 File Path: {}", props.getFilePath());
            if (props.getVault() != null && props.getVault().getAddress() != null) {
                log.info("🔐 Vault Address: {}", props.getVault().getAddress());
                log.info("🔑 Vault Secret Path: {}", props.getVault().getSecretPath());
            }
            log.info("==========================================================");
        };
    }
}
