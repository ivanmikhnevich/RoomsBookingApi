package ivanmikhnevich.orderapi.repository;

import ivanmikhnevich.orderapi.dao.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID>{
    List<Booking> findAll();
    Optional<Booking> findById(UUID id);
    List<Booking> findAllByOwnerSubject(String ownerSubject);

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        WHERE b.room.id = :roomId
          AND b.status = 'ACTIVE'
          AND b.startAt < :endAt
          AND b.endAt > :startAt
    """)
    boolean existsOverlappingBooking(
            @Param("roomId") UUID roomId,
            @Param("startAt") LocalDateTime startAt,
            @Param("endAt") LocalDateTime endAt
    );

    @Query("""
    SELECT COUNT(b) > 0 FROM Booking b
    WHERE b.room.id = :roomId
      AND b.id <> :excludeId
      AND b.status = 'CONFIRMED'
      AND b.startAt < :endAt
      AND b.endAt   > :startAt
    """)
    boolean existsOverlappingBookingForOther(UUID roomId, UUID excludeId, LocalDateTime startAt, LocalDateTime endAt);
}
