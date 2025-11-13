package com.example.vault_readerS.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Binds application properties under the prefix "secrets".
 *
 * Supported properties (examples):
 *
 *   # choose provider: "file", "aws", or "vault"
 *   secrets.provider=file
 *
 *   # file provider
 *   secrets.file-path=classpath:secrets.json
 *
 *   # vault provider (KV v2 example)
 *   secrets.vault.address=http://127.0.0.1:8200
 *   secrets.vault.token=s.<token>
 *   secrets.vault.secret-path=secret/data/myapp
 *
 * Notes:
 *  - Spring will bind kebab-case, snake_case or camelCase property names to these fields.
 *    For example "secrets.file-path" -> filePath, and "secrets.vault.secret-path" -> vault.secretPath.
 *  - Keep secrets (tokens) out of source control. Use environment variables or CI secret stores.
 */
@Component
@ConfigurationProperties(prefix = "secrets")
public class ReaderProperties {

    /**
     * Which provider to use. Expected values: "file", "aws", "vault".
     * Defaults to "file".
     */
    private String provider = "file";

    /**
     * Path to the secrets file when using the FileSecretProvider.
     * Accepts values like:
     *   - classpath:secrets.json
     *   - /absolute/path/to/secrets.json
     */
    private String filePath = "classpath:secrets.json";

    private final Vault vault = new Vault();

    // --- standard getters/setters ---

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        if (provider != null) this.provider = provider;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        if (filePath != null) this.filePath = filePath;
    }

    public Vault getVault() {
        return vault;
    }

    // --- convenience helpers ---

    /**
     * Return true when configured provider equals "vault" (case-insensitive).
     */
    public boolean isVaultProvider() {
        return "vault".equalsIgnoreCase(provider);
    }

    /**
     * Return true when configured provider equals "file" (case-insensitive).
     */
    public boolean isFileProvider() {
        return "file".equalsIgnoreCase(provider);
    }

    /**
     * Normalized file path (never null). Useful for the FileSecretProvider.
     */
    public String resolvedFilePath() {
        return filePath == null || filePath.isBlank() ? "classpath:secrets.json" : filePath.trim();
    }

    @Override
    public String toString() {
        return "ReaderProperties{" +
                "provider='" + provider + '\'' +
                ", filePath='" + filePath + '\'' +
                ", vault=" + vault +
                '}';
    }

    // --- inner Vault class ---

    public static class Vault {

        /**
         * Vault base address (e.g. http://127.0.0.1:8200)
         */
        private String address;

        /**
         * Vault token. Do NOT store token in repo.
         */
        private String token;

        /**
         * Secret path for KV engine (for KV v2 example: secret/data/myapp)
         */
        private String secretPath;

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }

        public String getToken() {
            return token;
        }

        public void setToken(String token) {
            this.token = token;
        }

        public String getSecretPath() {
            return secretPath;
        }

        public void setSecretPath(String secretPath) {
            this.secretPath = secretPath;
        }

        /**
         * Returns true if basic vault settings seem present.
         */
        public boolean isConfigured() {
            return !isBlank(address) && !isBlank(token) && !isBlank(secretPath);
        }

        @Override
        public String toString() {
            return "Vault{address='" + address + '\'' +
                    ", secretPath='" + secretPath + '\'' +
                    // do not print token
                    '}';
        }

        private static boolean isBlank(String s) {
            return s == null || s.trim().isEmpty();
        }
    }
}
