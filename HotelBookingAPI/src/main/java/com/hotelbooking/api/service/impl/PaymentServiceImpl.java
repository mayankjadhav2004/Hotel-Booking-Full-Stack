package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.PaymentRequest;
import com.hotelbooking.api.dto.PaymentResponse;
import com.hotelbooking.api.dto.PaymentStatusRequest;
import com.hotelbooking.api.entity.Booking;
import com.hotelbooking.api.entity.Payment;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.exception.UnauthorizedAccessException;
import com.hotelbooking.api.repository.BookingRepository;
import com.hotelbooking.api.repository.PaymentRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.PaymentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository payments;
    private final BookingRepository bookings;

    public PaymentServiceImpl(PaymentRepository payments, BookingRepository bookings) {
        this.payments = payments;
        this.bookings = bookings;
    }

    @Override
    @Transactional
    public PaymentResponse create(AppUserPrincipal principal, PaymentRequest request) {
        Booking booking = bookings.findById(request.bookingId())
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        ensureOwnerOrAdmin(principal, booking);
        if (payments.findByBookingId(booking.getId()).isPresent()) {
            throw new ConflictException("A payment already exists for this booking");
        }
        Payment payment = new Payment();
        payment.setBooking(booking);
        payment.setAmount(booking.getTotalAmount());
        payment.setPaymentMethod(request.paymentMethod().trim());
        return toResponse(payments.save(payment));
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponse get(AppUserPrincipal principal, Long id) {
        Payment payment = payments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        ensureOwnerOrAdmin(principal, payment.getBooking());
        return toResponse(payment);
    }

    @Override
    @Transactional
    public PaymentResponse updateStatus(AppUserPrincipal principal, Long id, PaymentStatusRequest request) {
        if (!isAdmin(principal)) {
            throw new UnauthorizedAccessException("Only administrators can update payment status");
        }
        Payment payment = payments.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        payment.setPaymentStatus(request.paymentStatus());
        if (request.transactionId() != null) {
            payment.setTransactionId(request.transactionId());
        }
        return toResponse(payment);
    }

    private void ensureOwnerOrAdmin(AppUserPrincipal principal, Booking booking) {
        if (!isAdmin(principal) && !booking.getUser().getId().equals(principal.getId())) {
            throw new UnauthorizedAccessException("You cannot access this payment");
        }
    }

    private boolean isAdmin(AppUserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(payment.getId(), payment.getBooking().getId(), payment.getAmount(),
                payment.getPaymentMethod(), payment.getPaymentStatus(), payment.getTransactionId(),
                payment.getCreatedAt());
    }
}
