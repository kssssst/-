package com.example.market.service;

import com.example.market.security.KeyStoreLoader;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.util.Base64;

@Service
@RequiredArgsConstructor
public class SignatureService {
    private final KeyStoreLoader keyStoreLoader;

    public String sign(Object data) throws Exception {
        // 1. Канонический JSON (сортировка ключей) с поддержкой Java 8 date/time
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule()); // добавлено
        mapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
        String canonicalJson = mapper.writeValueAsString(data);

        // 2. Подпись
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(keyStoreLoader.getPrivateKey());
        signature.update(canonicalJson.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = signature.sign();

        // 3. Base64
        return Base64.getEncoder().encodeToString(signatureBytes);
    }
}