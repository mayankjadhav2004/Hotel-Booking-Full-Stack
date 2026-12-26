package com.hotelbooking.api.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.hotelbooking.api.dto.HotelRequest;
import com.hotelbooking.api.entity.Hotel;
import com.hotelbooking.api.exception.ResourceNotFoundException;
import com.hotelbooking.api.repository.HotelRepository;
import com.hotelbooking.api.repository.ReviewRepository;
import com.hotelbooking.api.repository.RoomRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HotelServiceImplTest {
    @Mock private HotelRepository hotels;
    @Mock private RoomRepository rooms;
    @Mock private ReviewRepository reviews;
    @InjectMocks private HotelServiceImpl service;

    @Test
    void mapsValidatedRequestFieldsToEntityAndDto() {
        ModelMapper mapper = new com.hotelbooking.api.config.ModelMapperConfig().modelMapper();
        service = new HotelServiceImpl(hotels, rooms, reviews, mapper);
        when(hotels.save(any(Hotel.class))).thenAnswer(invocation -> invocation.getArgument(0));
        HotelRequest request = new HotelRequest("  Harbor Hotel ", "near the bay", "Paris",
                "10 Main Street", 4.5);

        var response = service.create(request);

        assertEquals("Harbor Hotel", response.name());
        assertEquals("Paris", response.location());
        assertEquals(4.5, response.rating());
    }

    @Test
    void getsHotelById() {
        Hotel hotel = org.mockito.Mockito.mock(Hotel.class);
        when(hotel.getName()).thenReturn("Harbor Hotel");
        when(hotel.getDescription()).thenReturn("Near the bay");
        when(hotel.getLocation()).thenReturn("Paris");
        when(hotel.getAddress()).thenReturn("10 Main Street");
        when(hotel.getRating()).thenReturn(4.5);
        when(hotels.findById(7L)).thenReturn(Optional.of(hotel));
        service = new HotelServiceImpl(hotels, rooms, reviews,
                new com.hotelbooking.api.config.ModelMapperConfig().modelMapper());

        var response = service.get(7L);

        assertEquals("Harbor Hotel", response.name());
        assertEquals("Paris", response.location());
        assertEquals(4.5, response.rating());
    }

    @Test
    void reportsMissingHotel() {
        when(hotels.findById(404L)).thenReturn(Optional.empty());
        service = new HotelServiceImpl(hotels, rooms, reviews,
                new com.hotelbooking.api.config.ModelMapperConfig().modelMapper());

        assertThrows(ResourceNotFoundException.class, () -> service.get(404L));
    }
}
