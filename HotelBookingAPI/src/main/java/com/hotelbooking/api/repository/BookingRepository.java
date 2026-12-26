package com.hotelbooking.api.repository;

import com.hotelbooking.api.entity.Booking;
import com.hotelbooking.api.enums.BookingStatus;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    @Query("""
            select distinct b.room.id from Booking b
            where b.room.id in :roomIds
              and b.bookingStatus <> :cancelled
              and b.checkInDateTime < :requestedCheckOutDateTime
              and b.checkOutDateTime > :requestedCheckInDateTime
            """)
    List<Long> findOverlappingRoomIds(@Param("roomIds") Collection<Long> roomIds,
                                      @Param("requestedCheckInDateTime") LocalDateTime checkInDateTime,
                                      @Param("requestedCheckOutDateTime") LocalDateTime checkOutDateTime,
                                      @Param("cancelled") BookingStatus cancelled);

    boolean existsByRoomId(Long roomId);

}
