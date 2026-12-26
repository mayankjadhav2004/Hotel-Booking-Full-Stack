package com.hotelbooking.api.repository;

import com.hotelbooking.api.entity.Room;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RoomRepository extends JpaRepository<Room, Long> {
    @Query("""
            select r from Room r join fetch r.hotel join fetch r.roomType
            where r.available = true
              and (:hotelId is null or r.hotel.id = :hotelId)
              and (:roomTypeId is null or r.roomType.id = :roomTypeId)
            order by r.hotel.name, r.roomNumber
            """)
    List<Room> findAvailableRooms(@Param("hotelId") Long hotelId, @Param("roomTypeId") Long roomTypeId);

    @Query("select r from Room r join fetch r.hotel join fetch r.roomType where r.id = :id")
    Optional<Room> findDetailedById(@Param("id") Long id);

    boolean existsByHotelId(Long hotelId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Room r join fetch r.hotel join fetch r.roomType where r.id = :id")
    Optional<Room> findByIdForUpdate(@Param("id") Long id);
}
