package com.example.market.security;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.security.KeyStore;
import java.security.PrivateKey;

@Component
public class KeyStoreLoader {
    @Value("${server.ssl.key-store}")
    private Resource keyStoreResource;

    @Value("${server.ssl.key-store-password}")
    private String keyStorePassword;

    @Value("${server.ssl.key-alias}")
    private String keyAlias;

    private PrivateKey privateKey;

    @PostConstruct
    public void init() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("JKS"); // или "PKCS12" в зависимости от типа хранилища
        try (InputStream is = keyStoreResource.getInputStream()) {
            keyStore.load(is, keyStorePassword.toCharArray());
        }
        privateKey = (PrivateKey) keyStore.getKey(keyAlias, keyStorePassword.toCharArray());
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }
}