package com.hotelbooking.api.repository;

import com.hotelbooking.api.entity.Review;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByHotelIdOrderByCreatedAtDesc(Long hotelId);
    boolean existsByHotelId(Long hotelId);
    List<Review> findByUserIdOrderByCreatedAtDesc(Long userId);
}
