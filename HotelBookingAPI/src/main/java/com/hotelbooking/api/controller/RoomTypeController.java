package com.hotelbooking.api.controller;

import com.hotelbooking.api.dto.RoomTypeResponse;
import com.hotelbooking.api.service.RoomTypeService;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/room-types")
public class RoomTypeController {
    private final RoomTypeService roomTypes;

    public RoomTypeController(RoomTypeService roomTypes) { this.roomTypes = roomTypes; }

    @GetMapping
    public List<RoomTypeResponse> list() { return roomTypes.list(); }

}
