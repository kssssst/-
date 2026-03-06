package com.example.market.controller;

import com.example.market.dto.*;
import com.example.market.exception.*;
import com.example.market.security.CustomUserDetails;
import com.example.market.service.LicenseService;
import com.example.market.service.SignatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api/licenses")
@RequiredArgsConstructor
public class LicenseController {
    private final LicenseService licenseService;
    private final SignatureService signatureService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LicenseDto> createLicense(@Valid @RequestBody CreateLicenseRequest request) {
        LicenseDto dto = licenseService.createLicense(request.getUserId(), request.getValidityDays());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{key}/activate")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LicenseDto> activateLicense(
            @PathVariable String key,
            @Valid @RequestBody ActivateRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = extractUserId(userDetails);
        LicenseDto dto = licenseService.activateLicense(key, request, userId);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{key}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<LicenseDto> checkLicense(@PathVariable String key) {
        LicenseDto dto = licenseService.checkLicense(key);
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/{key}/renew")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LicenseDto> renewLicense(
            @PathVariable String key,
            @RequestParam int days) {
        LicenseDto dto = licenseService.renewLicense(key, days);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{key}/ticket")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<TicketResponse> getTicket(@PathVariable String key) throws Exception {
        LicenseDto license = licenseService.checkLicense(key);

        Ticket ticket = new Ticket();
        ticket.setServerDate(Instant.now());
        ticket.setTtl(300); // 5 минут
        ticket.setActivationDate(license.getActivationDate() != null ? license.getActivationDate().toInstant(ZoneOffset.UTC) : null);
        ticket.setExpirationDate(license.getExpirationDate().toInstant(ZoneOffset.UTC));
        ticket.setUserId(license.getUserId());
        ticket.setDeviceId(license.getDeviceId());
        ticket.setBlocked(license.isBlocked());

        String signature = signatureService.sign(ticket);

        TicketResponse response = new TicketResponse();
        response.setTicket(ticket);
        response.setSignature(signature);

        return ResponseEntity.ok(response);
    }

    // Вспомогательный метод для извлечения ID пользователя из UserDetails
    private Long extractUserId(UserDetails userDetails) {
        if (userDetails instanceof CustomUserDetails) {
            return ((CustomUserDetails) userDetails).getId();
        }
        throw new IllegalStateException("UserDetails is not an instance of CustomUserDetails");
    }

    // Обработчики исключений (можно вынести в отдельный @ControllerAdvice)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler({LicenseAlreadyActivatedException.class, LicenseBlockedException.class, LicenseExpiredException.class})
    public ResponseEntity<String> handleLicenseConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleAccessDenied(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + ex.getMessage());
    }
}