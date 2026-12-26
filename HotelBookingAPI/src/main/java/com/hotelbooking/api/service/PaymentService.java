package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.PaymentRequest;
import com.hotelbooking.api.dto.PaymentResponse;
import com.hotelbooking.api.dto.PaymentStatusRequest;
import com.hotelbooking.api.security.AppUserPrincipal;

public interface PaymentService {
    PaymentResponse create(AppUserPrincipal user, PaymentRequest request);
    PaymentResponse get(AppUserPrincipal user, Long id);
    PaymentResponse updateStatus(AppUserPrincipal user, Long id, PaymentStatusRequest request);
}
