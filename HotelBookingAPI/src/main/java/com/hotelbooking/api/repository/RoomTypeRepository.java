package com.hotelbooking.api.repository;

import com.hotelbooking.api.entity.RoomType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    List<RoomType> findAllByOrderByNameAsc();
    Optional<RoomType> findByNameIgnoreCase(String name);
}
