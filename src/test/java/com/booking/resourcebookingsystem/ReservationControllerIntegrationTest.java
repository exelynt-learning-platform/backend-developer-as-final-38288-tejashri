package com.booking.resourcebookingsystem;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import com.booking.resourcebookingsystem.dto.LoginRequest;
import com.booking.resourcebookingsystem.dto.LoginResponse;
import com.booking.resourcebookingsystem.entity.Reservation;
import com.booking.resourcebookingsystem.entity.ReservationStatus;
import com.booking.resourcebookingsystem.entity.Resource;
import com.booking.resourcebookingsystem.entity.Role;
import com.booking.resourcebookingsystem.entity.User;
import com.booking.resourcebookingsystem.repository.ReservationRepository;
import com.booking.resourcebookingsystem.repository.ResourceRepository;
import com.booking.resourcebookingsystem.repository.UserRepository;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class ReservationControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @Test
    void applicationContextLoads() {
        assertNotNull(restTemplate);
    }

    @Test
    void reservationRepositoryExists() {
        assertNotNull(reservationRepository);
    }

    @Test
    void resourceRepositoryExists() {
        assertNotNull(resourceRepository);
    }

    @Test
    void userRepositoryExists() {
        assertNotNull(userRepository);
    }

    @Test
    void reservationStatusEnumShouldContainRequiredStatuses() {
        assertTrue(
                java.util.Arrays.asList(
                        ReservationStatus.values()
                ).contains(ReservationStatus.PENDING)
        );

        assertTrue(
                java.util.Arrays.asList(
                        ReservationStatus.values()
                ).contains(ReservationStatus.CONFIRMED)
        );

        assertTrue(
                java.util.Arrays.asList(
                        ReservationStatus.values()
                ).contains(ReservationStatus.CANCELLED)
        );
    }

        @Test
        void authenticatedUserCanAccessTheirReservation() {
        User owner = saveUser("owner");
        Reservation reservation = saveReservation(owner);
        String token = login(owner.getUsername());

        ResponseEntity<String> response = getReservation(
            reservation.getId(), token);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        }

        @Test
        void unauthorizedUserCannotAccessAnotherUsersReservation() {
        User owner = saveUser("owner");
        User otherUser = saveUser("other");
        Reservation reservation = saveReservation(owner);
        String token = login(otherUser.getUsername());

        ResponseEntity<String> response = getReservation(
            reservation.getId(), token);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().contains(
            "You cannot access this reservation"));
        }

        @Test
        void unauthenticatedRequestIsRejected() {
        User owner = saveUser("owner");
        Reservation reservation = saveReservation(owner);

        ResponseEntity<String> response = restTemplate.getForEntity(
            baseUrl + "/api/reservations/" + reservation.getId(),
            String.class);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        }

        private User saveUser(String usernamePrefix) {
        String username = usernamePrefix + UUID.randomUUID();
        return userRepository.save(new User(
            username,
            passwordEncoder.encode("password123"),
            username + "@example.com",
            Role.USER));
        }

        private Reservation saveReservation(User user) {
        Resource resource = resourceRepository.save(new Resource(
            "Test resource " + UUID.randomUUID(),
            "Integration test resource",
            true));

        Reservation reservation = new Reservation();
        reservation.setResource(resource);
        reservation.setUser(user);
        reservation.setStartTime(LocalDateTime.now().plusDays(1));
        reservation.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));
        reservation.setPrice(new BigDecimal("25.00"));
        reservation.setStatus(ReservationStatus.PENDING);
        return reservationRepository.save(reservation);
        }

        private String login(String username) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword("password123");

        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
            baseUrl + "/api/auth/login",
            request,
            LoginResponse.class);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        return response.getBody().token();
        }

        private ResponseEntity<String> getReservation(Long reservationId,
            String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<Void> request = new HttpEntity<>(headers);

        return restTemplate.exchange(
            baseUrl + "/api/reservations/" + reservationId,
            HttpMethod.GET,
            request,
            String.class);
        }
}