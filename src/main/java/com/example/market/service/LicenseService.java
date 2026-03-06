package com.example.market.service;

import com.example.market.dto.ActivateRequest;
import com.example.market.dto.LicenseDto;
import com.example.market.exception.*;
import com.example.market.model.*;
import com.example.market.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LicenseService {
    private final LicenseRepository licenseRepository;
    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    // Если используете LicenseHistoryRepository, добавьте:
    // private final LicenseHistoryRepository historyRepository;

    @Transactional
    public LicenseDto createLicense(Long userId, int validityDays) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        License license = new License();
        license.setLicenseKey(UUID.randomUUID().toString());
        license.setUser(user);
        license.setExpirationDate(LocalDateTime.now().plusDays(validityDays));
        license.setBlocked(false);
        // activationDate остаётся null
        License saved = licenseRepository.save(license);

        // Сохранить историю (опционально)
        // saveHistory(saved, "CREATED", "License created");

        return convertToDto(saved);
    }

    @Transactional
    public LicenseDto activateLicense(String licenseKey, ActivateRequest request, Long authenticatedUserId) {
        License license = licenseRepository.findByLicenseKey(licenseKey)
                .orElseThrow(() -> new ResourceNotFoundException("License not found with key: " + licenseKey));

        // Проверка принадлежности лицензии текущему пользователю
        if (!license.getUser().getId().equals(authenticatedUserId)) {
            throw new AccessDeniedException("You do not own this license");
        }

        if (license.isBlocked()) {
            throw new LicenseBlockedException("License is blocked");
        }
        if (license.getActivationDate() != null) {
            throw new LicenseAlreadyActivatedException("License already activated");
        }
        if (license.getExpirationDate().isBefore(LocalDateTime.now())) {
            throw new LicenseExpiredException("License has expired");
        }

        // Поиск или создание устройства
        Device device = deviceRepository.findByDeviceId(request.getDeviceId())
                .orElseGet(() -> {
                    Device newDevice = new Device();
                    newDevice.setDeviceId(request.getDeviceId());
                    newDevice.setDeviceName(request.getDeviceName());
                    newDevice.setUser(license.getUser());
                    newDevice.setFirstSeen(LocalDateTime.now());
                    newDevice.setLastSeen(LocalDateTime.now());
                    return deviceRepository.save(newDevice);
                });

        license.setDevice(device);
        license.setActivationDate(LocalDateTime.now());
        // Можно обновить expirationDate, если требуется, например:
        // license.setExpirationDate(LocalDateTime.now().plusDays(30));
        License updated = licenseRepository.save(license);

        // Обновить lastSeen устройства
        device.setLastSeen(LocalDateTime.now());
        deviceRepository.save(device);

        // saveHistory(updated, "ACTIVATED", "Activated on device " + device.getDeviceId());

        return convertToDto(updated);
    }

    @Transactional(readOnly = true)
    public LicenseDto checkLicense(String licenseKey) {
        License license = licenseRepository.findByLicenseKey(licenseKey)
                .orElseThrow(() -> new ResourceNotFoundException("License not found with key: " + licenseKey));
        return convertToDto(license);
    }

    @Transactional
    public LicenseDto renewLicense(String licenseKey, int extraDays) {
        License license = licenseRepository.findByLicenseKey(licenseKey)
                .orElseThrow(() -> new ResourceNotFoundException("License not found with key: " + licenseKey));
        if (license.isBlocked()) {
            throw new LicenseBlockedException("License is blocked");
        }
        LocalDateTime newExpiration = license.getExpirationDate().plusDays(extraDays);
        license.setExpirationDate(newExpiration);
        License updated = licenseRepository.save(license);

        // saveHistory(updated, "RENEWED", "Extended by " + extraDays + " days");

        return convertToDto(updated);
    }

    private LicenseDto convertToDto(License license) {
        LicenseDto dto = new LicenseDto();
        dto.setId(license.getId());
        dto.setLicenseKey(license.getLicenseKey());
        dto.setUserId(license.getUser().getId());
        dto.setDeviceId(license.getDevice() != null ? license.getDevice().getId() : null);
        dto.setActivationDate(license.getActivationDate());
        dto.setExpirationDate(license.getExpirationDate());
        dto.setBlocked(license.isBlocked());
        return dto;
    }

    // Опционально: метод для сохранения истории
    /*
    private void saveHistory(License license, String action, String details) {
        LicenseHistory history = new LicenseHistory();
        history.setLicense(license);
        history.setAction(action);
        history.setTimestamp(LocalDateTime.now());
        history.setDetails(details);
        historyRepository.save(history);
    }
    */
}