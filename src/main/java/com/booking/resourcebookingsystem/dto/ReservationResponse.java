package com.booking.resourcebookingsystem.dto;

import com.booking.resourcebookingsystem.entity.Reservation;
import com.booking.resourcebookingsystem.entity.ReservationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        Long resourceId,
        String resourceName,
        String username,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price,
        ReservationStatus status,
        LocalDateTime createdAt
) {
    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getResource().getId(),
                r.getResource().getName(),
                r.getUser().getUsername(),
                r.getStartTime(),
                r.getEndTime(),
                r.getPrice(),
                r.getStatus(),
                r.getCreatedAt()
        );
    }
}
