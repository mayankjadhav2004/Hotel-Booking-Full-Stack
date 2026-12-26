package com.hotelbooking.api.service.impl;

import com.hotelbooking.api.dto.RoomTypeResponse;
import com.hotelbooking.api.entity.RoomType;
import com.hotelbooking.api.repository.RoomTypeRepository;
import com.hotelbooking.api.service.RoomTypeService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RoomTypeServiceImpl implements RoomTypeService {
    private final RoomTypeRepository roomTypes;

    public RoomTypeServiceImpl(RoomTypeRepository roomTypes) {
        this.roomTypes = roomTypes;
    }

    @Override @Transactional(readOnly = true)
    public List<RoomTypeResponse> list() {
        return roomTypes.findAllByOrderByNameAsc().stream()
                .map(this::toResponse).toList();
    }

    private RoomTypeResponse toResponse(RoomType type) {
        return new RoomTypeResponse(type.getId(), type.getName(), type.getDescription());
    }
}
