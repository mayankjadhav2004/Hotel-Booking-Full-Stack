package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.HotelRequest;
import com.hotelbooking.api.dto.HotelResponse;
import com.hotelbooking.api.entity.Hotel;
import com.hotelbooking.api.exception.ConflictException;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.repository.HotelRepository;
import com.hotelbooking.api.repository.ReviewRepository;
import com.hotelbooking.api.repository.RoomRepository;
import com.hotelbooking.api.service.HotelService;
import java.util.List;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HotelServiceImpl implements HotelService {
    private final HotelRepository hotels;
    private final RoomRepository rooms;
    private final ReviewRepository reviews;
    private final ModelMapper mapper;

    public HotelServiceImpl(HotelRepository hotels, RoomRepository rooms, ReviewRepository reviews,
                            ModelMapper mapper) {
        this.hotels = hotels;
        this.rooms = rooms;
        this.reviews = reviews;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HotelResponse> list(String location) {
        List<Hotel> result = location == null || location.isBlank()
                ? hotels.findAllByOrderByNameAsc()
                : hotels.findByLocationContainingIgnoreCaseOrderByNameAsc(location.trim());
        return result.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public HotelResponse get(Long id) {
        return toResponse(find(id));
    }

    @Override
    @Transactional
    public HotelResponse create(HotelRequest request) {
        Hotel hotel = mapper.map(request, Hotel.class);
        hotel.setName(hotel.getName().trim());
        hotel.setLocation(hotel.getLocation().trim());
        hotel.setAddress(hotel.getAddress().trim());
        if (hotel.getRating() == null) hotel.setRating(0.0);
        return toResponse(hotels.save(hotel));
    }

    @Override
    @Transactional
    public HotelResponse update(Long id, HotelRequest request) {
        Hotel hotel = find(id);
        mapper.map(request, hotel);
        hotel.setName(hotel.getName().trim());
        hotel.setLocation(hotel.getLocation().trim());
        hotel.setAddress(hotel.getAddress().trim());
        if (hotel.getRating() == null) hotel.setRating(0.0);
        return toResponse(hotels.save(hotel));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Hotel hotel = find(id);
        if (rooms.existsByHotelId(id) || reviews.existsByHotelId(id)) {
            throw new ConflictException("Hotel cannot be deleted while referenced by rooms or reviews");
        }
        hotels.delete(hotel);
    }

    private Hotel find(Long id) {
        return hotels.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hotel not found"));
    }

    private HotelResponse toResponse(Hotel hotel) {
        return new HotelResponse(hotel.getId(), hotel.getName(), hotel.getDescription(), hotel.getLocation(),
                hotel.getAddress(), hotel.getRating(), hotel.getCreatedAt(), hotel.getUpdatedAt());
    }
}
