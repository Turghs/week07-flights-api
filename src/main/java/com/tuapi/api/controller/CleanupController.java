package com.tuapi.api.controller;

import com.tuapi.api.service.BookingService;
import com.tuapi.api.service.FlightService;
import com.tuapi.api.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cleanup")
public class CleanupController {

    private final UserService userService;
    private final FlightService flightService;
    private final BookingService bookingService;

    public CleanupController(UserService userService,
                             FlightService flightService,
                             BookingService bookingService) {
        this.userService = userService;
        this.flightService = flightService;
        this.bookingService = bookingService;
    }
    @DeleteMapping
    public ResponseEntity<?> cleanup() {
        userService.deleteAll();
        flightService.deleteAll();
        bookingService.deleteAll();
        return ResponseEntity.ok().build();
    }
}