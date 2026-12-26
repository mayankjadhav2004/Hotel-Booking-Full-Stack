package com.hotelbooking.api.repository;

import com.hotelbooking.api.entity.Hotel;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findAllByOrderByNameAsc();
    List<Hotel> findByLocationContainingIgnoreCaseOrderByNameAsc(String location);
}
