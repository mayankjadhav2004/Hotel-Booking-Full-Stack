package com.hotelbooking.api.config;

import com.hotelbooking.api.entity.RoomType;
import com.hotelbooking.api.repository.RoomTypeRepository;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RoomTypeSeeder {
    @Bean
    ApplicationRunner seedRoomTypes(RoomTypeRepository repository) {
        return args -> {
            List<RoomType> defaults = List.of(
                    roomType("Single", "Room designed for one guest"),
                    roomType("Double", "Room designed for two guests"),
                    roomType("Deluxe", "Upgraded room with additional amenities"),
                    roomType("Suite", "Spacious suite with separate living area"));
            for (RoomType type : defaults) {
                if (repository.findByNameIgnoreCase(type.getName()).isEmpty()) repository.save(type);
            }
        };
    }

    private RoomType roomType(String name, String description) {
        RoomType type = new RoomType();
        type.setName(name);
        type.setDescription(description);
        return type;
    }
}
