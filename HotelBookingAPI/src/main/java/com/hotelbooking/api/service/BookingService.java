package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.BookingRequest;
import com.hotelbooking.api.dto.BookingResponse;
import com.hotelbooking.api.security.AppUserPrincipal;
import java.util.List;
import java.time.LocalDateTime;

public interface BookingService {
    BookingResponse create(AppUserPrincipal user, BookingRequest request);
    List<BookingResponse> list(AppUserPrincipal user);
    List<BookingResponse> listAll();
    BookingResponse get(AppUserPrincipal user, Long id);
    BookingResponse cancel(AppUserPrincipal user, Long id);
    boolean checkAvailability(Long roomId, LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime);
}
