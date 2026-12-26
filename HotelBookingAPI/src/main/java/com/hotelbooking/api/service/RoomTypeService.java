package com.hotelbooking.api.service;

import com.hotelbooking.api.dto.RoomTypeResponse;
import java.util.List;

public interface RoomTypeService {
    List<RoomTypeResponse> list();
}
