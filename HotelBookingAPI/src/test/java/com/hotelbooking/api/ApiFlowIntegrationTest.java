package com.hotelbooking.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hotelbooking.api.dto.BookingRequest;
import com.hotelbooking.api.entity.User;
import com.hotelbooking.api.enums.Role;
import com.hotelbooking.api.exception.BookingNotAvailableException;
import com.hotelbooking.api.repository.RoomTypeRepository;
import com.hotelbooking.api.repository.UserRepository;
import com.hotelbooking.api.security.AppUserPrincipal;
import com.hotelbooking.api.service.BookingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ApiFlowIntegrationTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository users;
    @Autowired private RoomTypeRepository roomTypes;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private BookingService bookingService;

    private String adminEmail;
    private String adminPassword;

    @BeforeEach
    void createAdminAccount() {
        adminEmail = "admin-" + UUID.randomUUID() + "@example.com";
        adminPassword = "admin-password";
        User admin = new User();
        admin.setName("Test Admin");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);
        users.save(admin);
    }

    @Test
    void authenticatesBooksChecksOverlapAndUsesStoredPrice() throws Exception {
        String adminToken = login(adminEmail, adminPassword);
        JsonNode hotel = jsonRequest("POST", "/api/hotels", adminToken,
                Map.of("name", "Integration Hotel", "description", "Test property", "location", "Paris",
                        "address", "1 Main Street", "rating", 4.5));
        long hotelId = hotel.get("id").asLong();

        Long roomTypeId = roomTypes.findByNameIgnoreCase("Single").orElseThrow().getId();
        JsonNode room = jsonRequest("POST", "/api/hotels/" + hotelId + "/rooms", adminToken,
                Map.of("roomTypeId", roomTypeId, "roomNumber", "A-101",
                        "pricePerNight", new BigDecimal("145.75"), "capacity", 2));
        long roomId = room.get("id").asLong();

        assertTrue(containsRoom(jsonRequest("GET", "/api/rooms?hotelId=" + hotelId
                + "&roomTypeId=" + roomTypeId, null, null, 200), roomId));
        assertEquals(1, jsonRequest("GET", "/api/hotels?location=Paris", null, null, 200).size());

        String guestEmail = "guest-" + UUID.randomUUID() + "@example.com";
        JsonNode registeredGuest = jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "Test Guest", "email", guestEmail, "password", "guest-password",
                        "phoneNumber", "+33123456789"));
        assertEquals("+33123456789", registeredGuest.path("user").path("phoneNumber").asText());
        assertEquals("+33123456789",
                users.findByEmailIgnoreCase(guestEmail).orElseThrow().getPhoneNumber());
        String guestToken = login(guestEmail, "guest-password");

        JsonNode profile = jsonRequest("GET", "/api/users/me", guestToken, null, 200);
        assertEquals("USER", profile.path("role").asText());
        JsonNode updatedProfile = jsonRequest("PUT", "/api/users/me", guestToken,
                Map.of("name", "Updated Guest", "email", guestEmail, "phoneNumber", "+33111111111"), 200);
        assertEquals("Updated Guest", updatedProfile.path("name").asText());
        assertEquals("+33111111111", updatedProfile.path("phoneNumber").asText());
        assertEquals("USER", updatedProfile.path("role").asText());

        LocalDateTime checkIn = LocalDate.now().plusDays(10).atTime(15, 30);
        LocalDateTime checkOut = checkIn.plusDays(2).withHour(11).withMinute(15);
        assertTrue(jsonRequest("GET", availabilityPath(roomId, checkIn, checkOut), null, null, 200).asBoolean());
        JsonNode first = jsonRequest("POST", "/api/bookings", guestToken, bookingBody(roomId, checkIn, checkOut));
        assertEquals(0, first.get("totalAmount").decimalValue().compareTo(new BigDecimal("291.50")));
        assertEquals(checkIn, LocalDateTime.parse(first.path("checkInDateTime").asText()));
        assertEquals(checkOut, LocalDateTime.parse(first.path("checkOutDateTime").asText()));
        assertEquals("PENDING", first.path("bookingStatus").asText());
        assertEquals(users.findByEmailIgnoreCase(guestEmail).orElseThrow().getId(),
                first.path("userId").asLong());

        assertFalse(jsonRequest("GET", availabilityPath(roomId, checkIn, checkOut), null, null, 200).asBoolean());
        jsonRequest("POST", "/api/bookings", guestToken,
                bookingBody(roomId, checkIn.plusDays(1), checkOut.plusDays(1)), 409);

        JsonNode unavailable = jsonRequest("GET", "/api/rooms?hotelId=" + hotelId
                + "&checkInDateTime=" + checkIn + "&checkOutDateTime=" + checkOut, null, null, 200);
        assertFalse(containsRoom(unavailable, roomId));
        assertFalse(containsRoom(jsonRequest("GET", "/api/hotels/" + hotelId + "/rooms?checkInDateTime="
                + checkIn + "&checkOutDateTime=" + checkOut, null, null, 200), roomId));
        assertFalse(containsRoom(jsonRequest("GET", "/api/room-types/" + roomTypeId + "/rooms?hotelId=" + hotelId
                + "&checkInDateTime=" + checkIn + "&checkOutDateTime=" + checkOut, null, null, 200), roomId));
        assertTrue(jsonRequest("GET", availabilityPath(roomId, checkOut, checkOut.plusDays(2)),
                null, null, 200).asBoolean());
        assertFalse(jsonRequest("GET", availabilityPath(roomId, checkOut.minusHours(1), checkOut.plusHours(1)),
                null, null, 200).asBoolean());
        assertTrue(jsonRequest("GET", availabilityPath(roomId, checkOut.plusHours(1), checkOut.plusHours(3)),
                null, null, 200).asBoolean());
        JsonNode sameDayBooking = jsonRequest("POST", "/api/bookings", guestToken,
                bookingBody(roomId, checkOut, checkOut.plusHours(3)));
        assertEquals(0, sameDayBooking.get("totalAmount").decimalValue().compareTo(new BigDecimal("145.75")));
        assertFalse(jsonRequest("GET", availabilityPath(roomId, checkOut.plusHours(1), checkOut.plusHours(2)),
                null, null, 200).asBoolean());
        jsonRequest("POST", "/api/bookings", guestToken,
                bookingBody(roomId, checkOut.plusHours(1), checkOut.plusHours(2)), 409);

        long bookingId = first.get("id").asLong();
        JsonNode payment = jsonRequest("POST", "/api/payments", guestToken,
                Map.of("bookingId", bookingId, "paymentMethod", "CARD"));
        assertEquals("PENDING", payment.path("paymentStatus").asText());
        assertEquals("CARD", payment.path("paymentMethod").asText());
        jsonRequest("GET", "/api/payments/" + payment.get("id").asLong(), guestToken, null, 200);
        String otherGuestEmail = "other-guest-" + UUID.randomUUID() + "@example.com";
        jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "Other Guest", "email", otherGuestEmail, "password", "guest-password"));
        String otherGuestToken = login(otherGuestEmail, "guest-password");
        jsonRequest("GET", "/api/bookings/" + bookingId, otherGuestToken, null, 403);
        jsonRequest("PATCH", "/api/bookings/" + bookingId + "/cancel", otherGuestToken, null, 403);
        jsonRequest("GET", "/api/payments/" + payment.get("id").asLong(), otherGuestToken, null, 403);
        jsonRequest("PATCH", "/api/payments/" + payment.get("id").asLong() + "/status", guestToken,
                Map.of("paymentStatus", "SUCCESS"), 403);
        JsonNode updatedPayment = jsonRequest("PATCH", "/api/payments/" + payment.get("id").asLong() + "/status",
                adminToken, Map.of("paymentStatus", "SUCCESS", "transactionId", "txn-internal-123"), 200);
        assertEquals("SUCCESS", updatedPayment.path("paymentStatus").asText());
        assertEquals("txn-internal-123", updatedPayment.path("transactionId").asText());
        assertEquals("SUCCESS", jsonRequest("GET", "/api/payments/" + payment.get("id").asLong(),
                guestToken, null, 200).path("paymentStatus").asText());

        JsonNode review = jsonRequest("POST", "/api/reviews", guestToken,
                Map.of("hotelId", hotelId, "rating", 5, "comment", "Wonderful stay"));
        assertEquals(5, review.path("rating").asInt());
        assertEquals(1, jsonRequest("GET", "/api/hotels/" + hotelId + "/reviews", null, null, 200).size());
        assertEquals(1, jsonRequest("GET", "/api/reviews/my", guestToken, null, 200).size());

        JsonNode cancelled = jsonRequest("PATCH", "/api/bookings/" + bookingId + "/cancel", guestToken, null, 200);
        assertEquals("CANCELLED", cancelled.path("bookingStatus").asText());
        assertTrue(jsonRequest("GET", availabilityPath(roomId, checkIn, checkOut), null, null, 200).asBoolean());
        jsonRequest("DELETE", "/api/rooms/" + roomId, adminToken, null, 409);
        jsonRequest("DELETE", "/api/hotels/" + hotelId, adminToken, null, 409);
    }

    @Test
    void physicallyDeletesUnreferencedRoomAndHotel() throws Exception {
        String adminToken = login(adminEmail, adminPassword);
        JsonNode hotel = jsonRequest("POST", "/api/hotels", adminToken,
                Map.of("name", "Delete Hotel", "location", "Lyon", "address", "1 Main Street"));
        long hotelId = hotel.get("id").asLong();
        Long roomTypeId = roomTypes.findByNameIgnoreCase("Single").orElseThrow().getId();
        JsonNode room = jsonRequest("POST", "/api/hotels/" + hotelId + "/rooms", adminToken,
                Map.of("roomTypeId", roomTypeId, "roomNumber", "D-101",
                        "pricePerNight", new BigDecimal("100.00"), "capacity", 2));
        long roomId = room.get("id").asLong();

        jsonRequest("DELETE", "/api/rooms/" + roomId, adminToken, null, 204);
        jsonRequest("DELETE", "/api/hotels/" + hotelId, adminToken, null, 204);
        jsonRequest("GET", "/api/hotels/" + hotelId, null, null, 404);
    }

    @Test
    void rejectsAdminMutationByUserAndProtectsProfile() throws Exception {
        String guestEmail = "guest-" + UUID.randomUUID() + "@example.com";
        jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "Test Guest", "email", guestEmail, "password", "guest-password"));
        String guestToken = login(guestEmail, "guest-password");

        JsonNode error = jsonRequest("POST", "/api/hotels", guestToken,
                Map.of("name", "Forbidden Hotel", "location", "Paris", "address", "1 Main Street"), 403);
        assertEquals("Forbidden", error.get("error").asText());
        jsonRequest("GET", "/api/users/me", null, null, 401);
    }

    @Test
    void validatesBookingDateTimes() throws Exception {
        String guestEmail = "guest-" + UUID.randomUUID() + "@example.com";
        jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "Test Guest", "email", guestEmail, "password", "guest-password"));
        String guestToken = login(guestEmail, "guest-password");
        jsonRequest("POST", "/api/bookings", guestToken,
                Map.of("roomId", 1, "checkInDateTime", LocalDateTime.now().minusDays(1),
                        "checkOutDateTime", LocalDateTime.now().plusDays(1)), 400);
        LocalDateTime equalTime = LocalDateTime.now().plusDays(1);
        jsonRequest("POST", "/api/bookings", guestToken,
                Map.of("roomId", 1, "checkInDateTime", equalTime,
                        "checkOutDateTime", equalTime), 400);
    }

    @Test
    void serializesConcurrentOverlappingBookingRequests() throws Exception {
        String adminToken = login(adminEmail, adminPassword);
        JsonNode hotel = jsonRequest("POST", "/api/hotels", adminToken,
                Map.of("name", "Concurrent Booking Hotel", "location", "Rome", "address", "1 Main Street"));
        Long roomTypeId = roomTypes.findByNameIgnoreCase("Single").orElseThrow().getId();
        JsonNode room = jsonRequest("POST", "/api/hotels/" + hotel.get("id").asLong() + "/rooms", adminToken,
                Map.of("roomTypeId", roomTypeId, "roomNumber", "C-101",
                        "pricePerNight", new BigDecimal("110.00"), "capacity", 2));
        long roomId = room.get("id").asLong();

        String firstEmail = "concurrent-one-" + UUID.randomUUID() + "@example.com";
        String secondEmail = "concurrent-two-" + UUID.randomUUID() + "@example.com";
        jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "First Guest", "email", firstEmail, "password", "guest-password"));
        jsonRequest("POST", "/api/auth/register", null,
                Map.of("name", "Second Guest", "email", secondEmail, "password", "guest-password"));
        AppUserPrincipal firstUser = new AppUserPrincipal(users.findByEmailIgnoreCase(firstEmail).orElseThrow());
        AppUserPrincipal secondUser = new AppUserPrincipal(users.findByEmailIgnoreCase(secondEmail).orElseThrow());

        LocalDateTime checkIn = LocalDate.now().plusDays(20).atTime(15, 30);
        BookingRequest request = new BookingRequest(roomId, checkIn, checkIn.plusDays(2));
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<Boolean> first = executor.submit(() -> attemptBooking(firstUser, request, ready, start));
            Future<Boolean> second = executor.submit(() -> attemptBooking(secondUser, request, ready, start));
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();

            assertNotEquals(first.get(15, TimeUnit.SECONDS), second.get(15, TimeUnit.SECONDS),
                    "Exactly one overlapping booking request must succeed");
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean attemptBooking(AppUserPrincipal principal, BookingRequest request,
                                   CountDownLatch ready, CountDownLatch start) throws InterruptedException {
        ready.countDown();
        if (!start.await(5, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Concurrent booking test did not release its start barrier");
        }
        try {
            bookingService.create(principal, request);
            return true;
        } catch (BookingNotAvailableException expectedConflict) {
            return false;
        }
    }

    private String availabilityPath(long roomId, LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime) {
        return "/api/bookings/availability?roomId=" + roomId
                + "&checkInDateTime=" + checkInDateTime + "&checkOutDateTime=" + checkOutDateTime;
    }

    private String login(String email, String password) throws Exception {
        return jsonRequest("POST", "/api/auth/login", null,
                Map.of("email", email, "password", password), 200).get("accessToken").asText();
    }

    private Map<String, Object> bookingBody(long roomId, LocalDateTime checkInDateTime,
                                            LocalDateTime checkOutDateTime) {
        return Map.of("roomId", roomId, "checkInDateTime", checkInDateTime,
                "checkOutDateTime", checkOutDateTime);
    }

    private JsonNode jsonRequest(String method, String path, String token, Object body) throws Exception {
        return jsonRequest(method, path, token, body, 201);
    }

    private JsonNode jsonRequest(String method, String path, String token, Object body, int expectedStatus)
            throws Exception {
        var builder = switch (method) {
            case "POST" -> post(path);
            case "PUT" -> put(path);
            case "PATCH" -> patch(path);
            case "GET" -> get(path);
            case "DELETE" -> delete(path);
            default -> throw new IllegalArgumentException("Unsupported test method");
        };
        builder.contentType(MediaType.APPLICATION_JSON);
        if (token != null) builder.header("Authorization", "Bearer " + token);
        if (body != null) builder.content(objectMapper.writeValueAsString(body));
        MvcResult result = mvc.perform(builder).andExpect(status().is(expectedStatus)).andReturn();
        if (expectedStatus == 204 || result.getResponse().getContentAsString().isBlank()) {
            return objectMapper.createObjectNode();
        }
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private boolean containsRoom(JsonNode rooms, long roomId) {
        for (JsonNode room : rooms) {
            if (room.get("id").asLong() == roomId) return true;
        }
        return false;
    }
}
