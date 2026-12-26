package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.PaymentRequest;
import com.hotelbooking.api.dto.PaymentResponse;
import com.hotelbooking.api.dto.PaymentStatusRequest;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;

    public PaymentController(PaymentService payments) { this.payments = payments; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse create(@AuthenticationPrincipal AppUserPrincipal user,
                                  @Valid @RequestBody PaymentRequest request) {
        return payments.create(user, request);
    }

    @GetMapping("/{id}")
    public PaymentResponse get(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable Long id) {
        return payments.get(user, id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse updateStatus(@AuthenticationPrincipal AppUserPrincipal user, @PathVariable Long id,
                                        @Valid @RequestBody PaymentStatusRequest request) {
        return payments.updateStatus(user, id, request);
    }
}
