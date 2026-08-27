package com.booking.resourcebookingsystem.service;

import com.booking.resourcebookingsystem.dto.ReservationRequest;
import com.booking.resourcebookingsystem.dto.ReservationResponse;
import com.booking.resourcebookingsystem.dto.ReservationStatusRequest;
import com.booking.resourcebookingsystem.entity.Reservation;
import com.booking.resourcebookingsystem.entity.ReservationStatus;
import com.booking.resourcebookingsystem.entity.Resource;
import com.booking.resourcebookingsystem.entity.User;
import com.booking.resourcebookingsystem.repository.ReservationRepository;
import com.booking.resourcebookingsystem.repository.ResourceRepository;
import com.booking.resourcebookingsystem.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;

    public ReservationService(
            ReservationRepository reservationRepository,
            ResourceRepository resourceRepository,
            UserRepository userRepository) {

        this.reservationRepository = reservationRepository;
        this.resourceRepository = resourceRepository;
        this.userRepository = userRepository;
    }

    // CREATE RESERVATION
    @Transactional
    public ReservationResponse create(
            String username,
            ReservationRequest request) {

        validateTime(request);

        Resource resource = resourceRepository.findById(request.getResourceId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Resource not found: " + request.getResourceId()));

        if (!resource.isAvailable()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resource is currently unavailable");
        }

        if (reservationRepository.existsOverlappingReservation(
                resource.getId(),
                request.getStartTime(),
                request.getEndTime(),
                ReservationStatus.CANCELLED,
                null)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Resource is already booked for the requested time");
        }

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "User not found"));

        Reservation reservation = new Reservation();

        reservation.setResource(resource);
        reservation.setUser(user);
        reservation.setStartTime(request.getStartTime());
        reservation.setEndTime(request.getEndTime());
        reservation.setPrice(request.getPrice());
        reservation.setStatus(ReservationStatus.PENDING);

        return ReservationResponse.from(
                reservationRepository.save(reservation));
    }

    // GET RESERVATIONS
    @Transactional(readOnly = true)
    public Page<ReservationResponse> getAll(
            String username,
            boolean admin,
            ReservationStatus status,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        // Validate price filters
        if (minPrice != null &&
                minPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "minPrice cannot be negative");
        }

        if (maxPrice != null &&
                maxPrice.compareTo(BigDecimal.ZERO) < 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "maxPrice cannot be negative");
        }

        if (minPrice != null &&
                maxPrice != null &&
                minPrice.compareTo(maxPrice) > 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "minPrice cannot be greater than maxPrice");
        }

        // ADMIN sees all reservations
        // USER sees only their own reservations
        List<Reservation> reservations;

        if (admin) {
            reservations = reservationRepository.findAll();
        } else {
            reservations = reservationRepository
                    .findByUserUsernameOrderByStartTimeDesc(username);
        }

        // STATUS FILTER
        if (status != null) {
            reservations = reservations.stream()
                    .filter(reservation ->
                            reservation.getStatus() == status)
                    .toList();
        }

        // MIN PRICE FILTER
        if (minPrice != null) {
            reservations = reservations.stream()
                    .filter(reservation ->
                            reservation.getPrice()
                                    .compareTo(minPrice) >= 0)
                    .toList();
        }

        // MAX PRICE FILTER
        if (maxPrice != null) {
            reservations = reservations.stream()
                    .filter(reservation ->
                            reservation.getPrice()
                                    .compareTo(maxPrice) <= 0)
                    .toList();
        }

        // SORTING
        reservations = applySorting(
                reservations,
                pageable);

        // PAGINATION
        int start = (int) pageable.getOffset();

        if (start >= reservations.size()) {
            return new PageImpl<>(
                    List.of(),
                    pageable,
                    reservations.size());
        }

        int end = Math.min(
                start + pageable.getPageSize(),
                reservations.size());

        List<ReservationResponse> responses =
                reservations.subList(start, end)
                        .stream()
                        .map(ReservationResponse::from)
                        .toList();

        return new PageImpl<>(
                responses,
                pageable,
                reservations.size());
    }

    // SORT RESERVATIONS
    private List<Reservation> applySorting(
            List<Reservation> reservations,
            Pageable pageable) {

        if (pageable.getSort().isUnsorted()) {
            return reservations;
        }

        Comparator<Reservation> comparator = null;

        for (Sort.Order order : pageable.getSort()) {

            Comparator<Reservation> currentComparator = null;

            switch (order.getProperty()) {

                case "id":
                    currentComparator = Comparator.comparing(
                            Reservation::getId);
                    break;

                case "price":
                    currentComparator = Comparator.comparing(
                            Reservation::getPrice);
                    break;

                case "startTime":
                    currentComparator = Comparator.comparing(
                            Reservation::getStartTime);
                    break;

                case "endTime":
                    currentComparator = Comparator.comparing(
                            Reservation::getEndTime);
                    break;

                case "createdAt":
                    currentComparator = Comparator.comparing(
                            Reservation::getCreatedAt);
                    break;

                default:
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Invalid sort field: "
                                    + order.getProperty());
            }

            if (order.isDescending()) {
                currentComparator =
                        currentComparator.reversed();
            }

            if (comparator == null) {
                comparator = currentComparator;
            } else {
                comparator = comparator.thenComparing(
                        currentComparator);
            }
        }

        return reservations.stream()
                .sorted(comparator)
                .toList();
    }

    // GET RESERVATION BY ID
    @Transactional(readOnly = true)
    public ReservationResponse getById(
            Long id,
            String username,
            boolean admin) {

        Reservation reservation = findEntity(id);

        if (!admin &&
                !reservation.getUser()
                        .getUsername()
                        .equals(username)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot access this reservation");
        }

        return ReservationResponse.from(reservation);
    }

    // UPDATE RESERVATION STATUS
    @Transactional
    public ReservationResponse updateStatus(
            Long id,
            String username,
            boolean admin,
            ReservationStatusRequest request) {

        Reservation reservation = findEntity(id);

        if (!admin &&
                !reservation.getUser()
                        .getUsername()
                        .equals(username)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update this reservation");
        }

        // USER can only cancel
        if (!admin &&
                request.getStatus() != ReservationStatus.CANCELLED) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "USER can only cancel their reservation");
        }

        reservation.setStatus(request.getStatus());

        return ReservationResponse.from(
                reservationRepository.save(reservation));
    }

    // DELETE RESERVATION
    @Transactional
    public void delete(
            Long id,
            String username,
            boolean admin) {

        Reservation reservation = findEntity(id);

        if (!admin &&
                !reservation.getUser()
                        .getUsername()
                        .equals(username)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete this reservation");
        }

        reservationRepository.delete(reservation);
    }

    // FIND RESERVATION
    private Reservation findEntity(Long id) {

        return reservationRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Reservation not found: " + id));
    }

    // VALIDATE TIME
    private void validateTime(
            ReservationRequest request) {

        if (!request.getEndTime()
                .isAfter(request.getStartTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "endTime must be after startTime");
        }
    }
}