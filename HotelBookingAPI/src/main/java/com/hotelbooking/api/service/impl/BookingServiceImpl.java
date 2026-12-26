package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.BookingRequest;
import com.hotelbooking.api.dto.BookingResponse;
import com.hotelbooking.api.entity.Booking;
import com.hotelbooking.api.entity.Room;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.enums.BookingStatus;
import com.hotelbooking.api.exception.BookingNotAvailableException;
import com.hotelbooking.api.exception.InvalidBookingDateException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.exception.UnauthorizedAccessException;
import com.hotelbooking.api.exception.UnauthorizedException;
import com.hotelbooking.api.repository.BookingRepository;
import com.hotelbooking.api.repository.RoomRepository;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.BookingService;
import com.hotelbooking.api.util.BookingPricing;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookingServiceImpl implements BookingService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final UserRepository users;

    public BookingServiceImpl(BookingRepository bookings, RoomRepository rooms, UserRepository users) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.users = users;
    }

    @Override
    @Transactional
    public BookingResponse create(AppUserPrincipal principal, BookingRequest request) {
        validateDateTimes(request.checkInDateTime(), request.checkOutDateTime());

        Room room = rooms.findByIdForUpdate(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        if (!room.isAvailable()) {
            throw new BookingNotAvailableException("Room is not available for booking");
        }
        if (!bookings.findOverlappingRoomIds(List.of(room.getId()), request.checkInDateTime(),
                request.checkOutDateTime(), BookingStatus.CANCELLED).isEmpty()) {
            throw new BookingNotAvailableException("Room is not available for the selected dates");
        }

        User user = users.findById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user no longer exists"));
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setCheckInDateTime(request.checkInDateTime());
        booking.setCheckOutDateTime(request.checkOutDateTime());
        booking.setTotalAmount(BookingPricing.total(room.getPricePerNight(),
                request.checkInDateTime(), request.checkOutDateTime()));
        booking.setBookingStatus(BookingStatus.PENDING);
        return toResponse(bookings.save(booking));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> list(AppUserPrincipal principal) {
        return bookings.findByUserIdOrderByCreatedAtDesc(principal.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponse> listAll() {
        return bookings.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse get(AppUserPrincipal principal, Long id) {
        return toResponse(findAccessible(principal, id));
    }

    @Override
    @Transactional
    public BookingResponse cancel(AppUserPrincipal principal, Long id) {
        Booking booking = findAccessible(principal, id);
        booking.setBookingStatus(BookingStatus.CANCELLED);
        return toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkAvailability(Long roomId, LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime) {
        validateDateTimes(checkInDateTime, checkOutDateTime);
        Room room = rooms.findDetailedById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        if (!room.isAvailable()) return false;
        return bookings.findOverlappingRoomIds(List.of(room.getId()), checkInDateTime, checkOutDateTime,
                BookingStatus.CANCELLED).isEmpty();
    }

    private Booking findAccessible(AppUserPrincipal principal, Long id) {
        Booking booking = bookings.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found"));
        if (!isAdmin(principal) && !booking.getUser().getId().equals(principal.getId())) {
            throw new UnauthorizedAccessException("You cannot access this booking");
        }
        return booking;
    }

    private boolean isAdmin(AppUserPrincipal principal) {
        return principal.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private void validateDateTimes(LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime) {
        if (checkInDateTime == null || checkOutDateTime == null || !checkOutDateTime.isAfter(checkInDateTime)) {
            throw new InvalidBookingDateException("Check-out must be after check-in");
        }
        if (checkInDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidBookingDateException("Check-in cannot be in the past");
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return new BookingResponse(booking.getId(), booking.getUser().getId(), booking.getRoom().getId(),
                booking.getRoom().getHotel().getName(), booking.getRoom().getRoomNumber(),
                booking.getCheckInDateTime(), booking.getCheckOutDateTime(), booking.getTotalAmount(),
                booking.getBookingStatus(), booking.getCreatedAt(), booking.getUpdatedAt());
    }
}
