package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.RoomRequest;
import com.hotelbooking.api.dto.RoomResponse;
import com.hotelbooking.api.entity.Hotel;
import com.hotelbooking.api.entity.Room;
import com.hotelbooking.api.entity.RoomType;
import com.hotelbooking.api.enums.BookingStatus;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.exception.InvalidBookingDateException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.repository.BookingRepository;
import com.hotelbooking.api.repository.HotelRepository;
import com.hotelbooking.api.repository.RoomRepository;
import com.hotelbooking.api.repository.RoomTypeRepository;
import com.hotelbooking.api.service.RoomService;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomServiceImpl implements RoomService {
    private final RoomRepository rooms;
    private final BookingRepository bookings;
    private final HotelRepository hotels;
    private final RoomTypeRepository roomTypes;
    private final ModelMapper mapper;

    public RoomServiceImpl(RoomRepository rooms, BookingRepository bookings, HotelRepository hotels,
                           RoomTypeRepository roomTypes, ModelMapper mapper) {
        this.rooms = rooms;
        this.bookings = bookings;
        this.hotels = hotels;
        this.roomTypes = roomTypes;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomResponse> list(Long hotelId, Long roomTypeId,
                                   LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime) {
        if ((checkInDateTime == null) != (checkOutDateTime == null)) {
            throw new InvalidBookingDateException("Both checkInDateTime and checkOutDateTime are required");
        }
        if (checkInDateTime != null) validateDateTimes(checkInDateTime, checkOutDateTime);
        if (hotelId != null && !hotels.existsById(hotelId)) {
            throw new ResourceNotFoundException("Hotel not found");
        }
        if (roomTypeId != null && !roomTypes.existsById(roomTypeId)) {
            throw new ResourceNotFoundException("Room type not found");
        }
        List<Room> result = rooms.findAvailableRooms(hotelId, roomTypeId);
        if (checkInDateTime != null && !result.isEmpty()) {
            List<Long> roomIds = result.stream().map(Room::getId).toList();
            Set<Long> overlappingRoomIds = new HashSet<>(bookings.findOverlappingRoomIds(
                    roomIds, checkInDateTime, checkOutDateTime, BookingStatus.CANCELLED));
            result = result.stream().filter(room -> !overlappingRoomIds.contains(room.getId())).toList();
        }
        return result.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse get(Long id) {
        return toResponse(findRoom(id));
    }

    @Override
    @Transactional
    public RoomResponse create(Long hotelId, RoomRequest request) {
        Hotel hotel = hotels.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
        RoomType type = roomTypes.findById(request.roomTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Room type not found"));
        Room room = mapper.map(request, Room.class);
        room.setHotel(hotel);
        room.setRoomType(type);
        room.setRoomNumber(room.getRoomNumber().trim());
        room.setAvailable(request.available() == null || request.available());
        return toResponse(rooms.save(room));
    }

    @Override
    @Transactional
    public RoomResponse update(Long id, RoomRequest request) {
        Room room = findRoom(id);
        RoomType type = roomTypes.findById(request.roomTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Room type not found"));
        boolean available = room.isAvailable();
        mapper.map(request, room);
        room.setRoomType(type);
        room.setRoomNumber(room.getRoomNumber().trim());
        room.setAvailable(request.available() == null ? available : request.available());
        return toResponse(rooms.save(room));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Room room = rooms.findById(id).orElseThrow(() -> new ResourceNotFoundException("Room not found"));
        if (bookings.existsByRoomId(id)) {
            throw new ConflictException("Room cannot be deleted while referenced by bookings");
        }
        rooms.delete(room);
    }

    private Room findRoom(Long id) {
        return rooms.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found"));
    }

    private void validateDateTimes(LocalDateTime checkInDateTime, LocalDateTime checkOutDateTime) {
        if (!checkOutDateTime.isAfter(checkInDateTime)) {
            throw new InvalidBookingDateException("Check-out must be after check-in");
        }
        if (checkInDateTime.isBefore(LocalDateTime.now())) {
            throw new InvalidBookingDateException("Check-in cannot be in the past");
        }
    }

    private RoomResponse toResponse(Room room) {
        return new RoomResponse(room.getId(), room.getHotel().getId(), room.getHotel().getName(),
                room.getRoomType().getId(), room.getRoomType().getName(), room.getRoomNumber(),
                room.getPricePerNight(), room.getCapacity(), room.isAvailable());
    }
}
