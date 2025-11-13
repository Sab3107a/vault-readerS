package com.example.vault_readerS.controller;

import com.example.vault_readerS.service.SecretService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/secrets")
public class SecretController {

    private static final Logger log = LoggerFactory.getLogger(SecretController.class);

    private final SecretService service;

    public SecretController(SecretService service) {
        this.service = service;
        log.info("SecretController initialized.");
    }

    @GetMapping("/{key}")
    public ResponseEntity<?> getSecret(@PathVariable String key) {
        return service.getSecret(key)
                .map(value -> ResponseEntity.ok(Map.of("key", key, "value", value)))
                .orElseGet(() -> {
                    log.warn("Secret '{}' not found.", key);
                    return ResponseEntity.notFound().build();
                });
    }

    @GetMapping
    public ResponseEntity<Map<String, String>> getAllSecrets() {
        Map<String, String> all = service.getAllSecrets();
        if (all.isEmpty()) {
            log.warn("No secrets found.");
        } else {
            log.info("Retrieved {} secrets.", all.size());
        }
        return ResponseEntity.ok(all);
    }
}
