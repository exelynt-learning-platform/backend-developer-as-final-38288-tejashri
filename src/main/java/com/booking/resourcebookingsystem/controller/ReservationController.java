package com.booking.resourcebookingsystem.controller;

import com.booking.resourcebookingsystem.dto.ReservationRequest;
import com.booking.resourcebookingsystem.dto.ReservationResponse;
import com.booking.resourcebookingsystem.dto.ReservationStatusRequest;
import com.booking.resourcebookingsystem.entity.ReservationStatus;
import com.booking.resourcebookingsystem.service.ReservationService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/reservations")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(
            @Valid @RequestBody ReservationRequest request,
            Authentication authentication) {

        return reservationService.create(
                authentication.getName(),
                request);
    }

    @GetMapping
    public Page<ReservationResponse> getAll(
            @RequestParam(required = false) ReservationStatus status,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @PageableDefault(size = 10, sort = "startTime")
            Pageable pageable,
            Authentication authentication) {

        boolean admin = hasRole(authentication, "ROLE_ADMIN");

        return reservationService.getAll(
                authentication.getName(),
                admin,
                status,
                minPrice,
                maxPrice,
                pageable);
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(
            @PathVariable Long id,
            Authentication authentication) {

        boolean admin = hasRole(authentication, "ROLE_ADMIN");

        return reservationService.getById(
                id,
                authentication.getName(),
                admin);
    }

    @PatchMapping("/{id}/status")
    public ReservationResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ReservationStatusRequest request,
            Authentication authentication) {

        boolean admin = hasRole(authentication, "ROLE_ADMIN");

        return reservationService.updateStatus(
                id,
                authentication.getName(),
                admin,
                request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id,
            Authentication authentication) {

        boolean admin = hasRole(authentication, "ROLE_ADMIN");

        reservationService.delete(
                id,
                authentication.getName(),
                admin);
    }

    private boolean hasRole(
            Authentication authentication,
            String role) {

        return authentication.getAuthorities()
                .stream()
                .anyMatch(a ->
                        a.getAuthority().equals(role));
    }
}