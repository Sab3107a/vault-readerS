package com.example.vault_readerS.service;

import com.example.vault_readerS.config.ReaderProperties;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class SecretServiceTest {

    private ApplicationContext ctx;
    private ReaderProperties props;
    private SecretService secretService;

    @BeforeEach
    void setup() {
        ctx = Mockito.mock(ApplicationContext.class);
        props = new ReaderProperties();
        props.setProvider("file"); // choose "file" provider

        // create a stub provider and register in context mock
        SecretProvider provider = new SecretProvider() {
            @Override
            public Optional<String> getSecret(String key) {
                if ("db-password".equals(key)) return Optional.of("pass123");
                return Optional.empty();
            }
            @Override
            public Map<String, String> getAllSecrets() {
                return Map.of("db-password", "pass123");
            }
        };

        when(ctx.getBean("file")).thenReturn(provider);
        secretService = new SecretService(ctx, props);
    }

    @Test
    void testGetSecretFound() {
        Optional<String> s = secretService.getSecret("db-password");
        assertTrue(s.isPresent());
        assertEquals("pass123", s.get());
    }

    @Test
    void testGetSecretNotFound() {
        Optional<String> s = secretService.getSecret("nope");
        assertTrue(s.isEmpty());
    }

    @Test
    void testGetAllSecrets() {
        Map<String, String> all = secretService.getAllSecrets();
        assertEquals(1, all.size());
        assertEquals("pass123", all.get("db-password"));
    }
}
