package com.tuapi.api.controller;

import com.auth0.jwt.JWT;
import com.tuapi.api.dto.*;
import com.tuapi.api.service.BookingEmailService;
import com.tuapi.api.service.BookingService;
import com.tuapi.api.service.FlightService;
import com.tuapi.api.service.UserService;
import com.tuapi.api.util.DateParser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/flights")
public class FlightController {
    private final FlightService flightService;
    private final UserService userService;
    private final BookingService bookingService;
    private final BookingEmailService bookingEmailService;

    public FlightController(FlightService flightService,
                            UserService userService,
                            BookingService bookingService,
                            BookingEmailService bookingEmailService) {
        this.flightService = flightService;
        this.userService = userService;
        this.bookingService = bookingService;
        this.bookingEmailService = bookingEmailService;
    }
    @PostMapping("/create")
    public ResponseEntity<NewIdDTO> create(@RequestBody NewFlightRequestDTO dto) {
        try {
            return ResponseEntity.status(201).body(flightService.create(dto));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
    @PostMapping("/create-many")
    public ResponseEntity<?> createMany(@RequestBody CreateManyFlightsDTO dto) {
        if (dto == null || dto.inputs() == null || dto.inputs().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        try {
            for (NewFlightRequestDTO in : dto.inputs()) {
                flightService.create(in);
            }
            return ResponseEntity.status(201).build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
    @GetMapping("/search")
    public ResponseEntity<FlightSearchResponseDTO> search(
            @RequestParam(required = false) String flightNumber,
            @RequestParam(required = false) String airlineName,
            @RequestParam(required = false) String estDepartureTimeFrom,
            @RequestParam(required = false) String estDepartureTimeTo
    ) {
        Instant from = null, to = null;
        try {
            if (estDepartureTimeFrom != null) from = DateParser.parseInput(estDepartureTimeFrom);
            if (estDepartureTimeTo != null)   to   = DateParser.parseInput(estDepartureTimeTo);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
        List<Map<String,Object>> rows = flightService.search(flightNumber, airlineName, from, to);
        var items = rows.stream().map(r ->
                new FlightItemDTO(
                        (String) r.get("id"),
                        (String) r.get("airlineName"),
                        (String) r.get("flightNumber"),
                        (String) r.get("estDepartureTime"),
                        (String) r.get("estArrivalTime"),
                        (Integer) r.get("availableSeats")
                )
        ).toList();

        return ResponseEntity.ok(new FlightSearchResponseDTO(items));
    }
    @PostMapping("/book")
    public ResponseEntity<NewIdDTO> book(@RequestBody FlightBookRequestDTO dto, HttpServletRequest request) {
        if (dto == null || dto.flightId() == null) return ResponseEntity.badRequest().build();
        String auth = request.getHeader("Authorization");
        String email = null;
        if (auth != null && auth.startsWith("Bearer ")) {
            try {
                email = JWT.decode(auth.substring(7)).getSubject();
            } catch (Exception ignore) {}
        }
        if (email == null) return ResponseEntity.badRequest().build();
        var userRow = userService.getByEmail(email);
        if (userRow == null) return ResponseEntity.badRequest().build();
        String customerId = userRow.get("id");
        String customerFirst = userRow.get("firstName");
        String customerLast  = userRow.get("lastName");
        var flight = flightService.findById(dto.flightId());
        if (flight == null) return ResponseEntity.badRequest().build();
        try {
            flightService.decrementSeat(dto.flightId());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
        Instant dep = Instant.parse((String) flight.get("estDepartureTime"));
        if (dep.isBefore(Instant.now())) return ResponseEntity.badRequest().build();
        Instant arr = Instant.parse((String) flight.get("estArrivalTime"));
        var existing = bookingService.getByCustomer(customerId);
        boolean overlaps = existing.stream().anyMatch(b -> {
            Instant dep2 = Instant.parse(b.estDepartureTime());
            Instant arr2 = Instant.parse(b.estArrivalTime());
            return dep.isBefore(arr2) && dep2.isBefore(arr);
        });
        if (overlaps) return ResponseEntity.badRequest().build();
        String bookingId = bookingService.createBooking(
                customerId, customerFirst, customerLast, flight
        );
        var bookingDto = bookingService.getBooking(bookingId);
        if (bookingDto != null) {
            bookingEmailService.writeEmailFile(bookingDto);
        }
        return ResponseEntity.ok(new NewIdDTO(bookingId));
    }
    @GetMapping("/book/{id}")
    public ResponseEntity<BookingDTO> getBooking(@PathVariable String id) {
        var dto = bookingService.getBooking(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }
}