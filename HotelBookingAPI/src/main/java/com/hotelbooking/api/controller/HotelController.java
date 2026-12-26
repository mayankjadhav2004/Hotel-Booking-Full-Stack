package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.HotelRequest;
import com.hotelbooking.api.dto.HotelResponse;
import com.hotelbooking.api.service.HotelService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/hotels")
public class HotelController {
    private final HotelService hotels;

    public HotelController(HotelService hotels) { this.hotels = hotels; }

    @GetMapping
    public List<HotelResponse> list(@RequestParam(required = false) String location) {
        return hotels.list(location);
    }

    @GetMapping("/{id}")
    public HotelResponse get(@PathVariable Long id) { return hotels.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public HotelResponse create(@Valid @RequestBody HotelRequest request) { return hotels.create(request); }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public HotelResponse update(@PathVariable Long id, @Valid @RequestBody HotelRequest request) {
        return hotels.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) { hotels.delete(id); }
}
