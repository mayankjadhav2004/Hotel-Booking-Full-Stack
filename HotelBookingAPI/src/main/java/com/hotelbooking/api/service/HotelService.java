package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.HotelRequest;
import com.hotelbooking.api.dto.HotelResponse;
import java.util.List;

public interface HotelService {
    List<HotelResponse> list(String location);
    HotelResponse get(Long id);
    HotelResponse create(HotelRequest request);
    HotelResponse update(Long id, HotelRequest request);
    void delete(Long id);
}
