package com.booking.resourcebookingsystem.dto;

import com.booking.resourcebookingsystem.entity.ReservationStatus;
import jakarta.validation.constraints.NotNull;

public class ReservationStatusRequest {

    @NotNull
    private ReservationStatus status;

    public ReservationStatus getStatus() { return status; }
    public void setStatus(ReservationStatus status) { this.status = status; }
}
