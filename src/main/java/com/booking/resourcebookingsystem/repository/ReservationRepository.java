package com.booking.resourcebookingsystem.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.booking.resourcebookingsystem.entity.Reservation;
import com.booking.resourcebookingsystem.entity.ReservationStatus;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    // USER: get only their own reservations
    List<Reservation> findByUserUsernameOrderByStartTimeDesc(
            String username);

    // Check overlapping reservations
    @Query("""
        SELECT COUNT(r) > 0
        FROM Reservation r
        WHERE r.resource.id = :resourceId
          AND r.status <> :cancelled
          AND r.startTime < :endTime
          AND r.endTime > :startTime
          AND (:reservationId IS NULL OR r.id <> :reservationId)
    """)
    boolean existsOverlappingReservation(
            @Param("resourceId") Long resourceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("cancelled") ReservationStatus cancelled,
            @Param("reservationId") Long reservationId);
}