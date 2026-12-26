package com.hotelbooking.api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hotelbooking.api.dto.BookingRequest;
import com.hotelbooking.api.entity.Booking;
import com.hotelbooking.api.entity.Hotel;
import com.hotelbooking.api.entity.Room;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.enums.BookingStatus;
import com.hotelbooking.api.exception.ApiException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.repository.BookingRepository;
import com.hotelbooking.api.repository.RoomRepository;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class BookingServiceImplTest {
    @Mock private BookingRepository bookings;
    @Mock private RoomRepository rooms;
    @Mock private UserRepository users;
    @InjectMocks private BookingServiceImpl service;

    private AppUserPrincipal principal;
    private User user;
    private Room room;

    @BeforeEach
    void setUp() {
        user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);
        user.setName("Guest");
        user.setEmail("guest@example.com");
        user.setPassword("encoded");
        principal = new AppUserPrincipal(user);

        Hotel hotel = org.mockito.Mockito.mock(Hotel.class);
        lenient().when(hotel.getName()).thenReturn("Example Hotel");
        room = org.mockito.Mockito.mock(Room.class);
        lenient().when(room.getId()).thenReturn(8L);
        lenient().when(room.getHotel()).thenReturn(hotel);
        lenient().when(room.getRoomNumber()).thenReturn("101");
        lenient().when(room.getPricePerNight()).thenReturn(new BigDecimal("125.50"));
        lenient().when(room.isAvailable()).thenReturn(true);
    }

    @Test
    void createsPendingBookingWithServerCalculatedTotalAndLockedRoom() {
        LocalDateTime checkIn = LocalDate.now().plusDays(2).atTime(15, 30);
        LocalDateTime checkOut = checkIn.plusDays(3);
        when(rooms.findByIdForUpdate(8L)).thenReturn(Optional.of(room));
        when(bookings.findOverlappingRoomIds(List.of(8L), checkIn, checkOut, BookingStatus.CANCELLED))
                .thenReturn(List.of());
        when(users.findById(42L)).thenReturn(Optional.of(user));
        when(bookings.save(any(Booking.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.create(principal, new BookingRequest(8L, checkIn, checkOut));

        assertEquals(new BigDecimal("376.50"), result.totalAmount());
        assertEquals(checkIn, result.checkInDateTime());
        assertEquals(checkOut, result.checkOutDateTime());
        assertEquals(BookingStatus.PENDING, result.bookingStatus());
        InOrder order = inOrder(rooms, bookings);
        order.verify(rooms).findByIdForUpdate(8L);
        order.verify(bookings).findOverlappingRoomIds(List.of(8L), checkIn, checkOut, BookingStatus.CANCELLED);
        order.verify(bookings).save(any(Booking.class));
        ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
        verify(bookings).save(saved.capture());
        assertEquals(new BigDecimal("376.50"), saved.getValue().getTotalAmount());
    }

    @Test
    void rejectsStrictDateTimeOverlapBeforeSaving() {
        LocalDateTime checkIn = LocalDate.now().plusDays(1).atTime(15, 30);
        LocalDateTime checkOut = checkIn.plusDays(1);
        when(rooms.findByIdForUpdate(8L)).thenReturn(Optional.of(room));
        when(bookings.findOverlappingRoomIds(List.of(8L), checkIn, checkOut, BookingStatus.CANCELLED))
                .thenReturn(List.of(8L));

        ApiException error = assertThrows(ApiException.class,
                () -> service.create(principal, new BookingRequest(8L, checkIn, checkOut)));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(bookings, never()).save(any(Booking.class));
        verify(users, never()).findById(any());
    }

    @Test
    void rejectsCheckoutThatDoesNotFollowCheckinBeforeLookingUpRoom() {
        LocalDateTime checkIn = LocalDate.now().plusDays(2).atTime(15, 30);

        ApiException error = assertThrows(ApiException.class,
                () -> service.create(principal, new BookingRequest(8L, checkIn, checkIn)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verify(rooms, never()).findByIdForUpdate(any());
    }

    @Test
    void rejectsRoomMarkedUnavailableWhileHoldingTheRoomLock() {
        LocalDateTime checkIn = LocalDate.now().plusDays(2).atTime(15, 30);
        LocalDateTime checkOut = checkIn.plusDays(1);
        when(rooms.findByIdForUpdate(8L)).thenReturn(Optional.of(room));
        when(room.isAvailable()).thenReturn(false);

        ApiException error = assertThrows(ApiException.class,
                () -> service.create(principal, new BookingRequest(8L, checkIn, checkOut)));

        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        verify(bookings, never()).findOverlappingRoomIds(anyCollection(), any(), any(), any());
        verify(bookings, never()).save(any(Booking.class));
    }

    @Test
    void reportsMissingRoom() {
        LocalDateTime checkIn = LocalDate.now().plusDays(2).atTime(15, 30);
        when(rooms.findByIdForUpdate(8L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.create(principal, new BookingRequest(8L, checkIn, checkIn.plusDays(1))));

        verify(bookings, never()).save(any(Booking.class));
    }

    @Test
    void cancelsOwnedBooking() {
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setCheckInDateTime(LocalDate.now().plusDays(2).atTime(15, 30));
        booking.setCheckOutDateTime(LocalDate.now().plusDays(3).atTime(11, 0));
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        when(bookings.findById(15L)).thenReturn(Optional.of(booking));

        var result = service.cancel(principal, 15L);

        assertEquals(BookingStatus.CANCELLED, result.bookingStatus());
        assertEquals(BookingStatus.CANCELLED, booking.getBookingStatus());
    }
}
