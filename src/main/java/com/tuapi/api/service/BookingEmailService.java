package com.tuapi.api.service;

import com.tuapi.api.dto.BookingDTO;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Service
public class BookingEmailService {

    public void writeEmailFile(BookingDTO booking) {
        try {
            String home = System.getProperty("user.home");
            String filename = "flight_booking_email_" + booking.id() + ".txt";
            Path out = Paths.get(home, "Downloads", filename);

            String body =
                    "Booking ID: " + booking.id() + System.lineSeparator() +
                            "Booking Date: " + booking.bookingDate() + System.lineSeparator() +
                            "Flight ID: " + booking.flightId() + System.lineSeparator() +
                            "Flight Number: " + booking.flightNumber() + System.lineSeparator() +
                            "Customer: " + booking.customerFirstName() + " " + booking.customerLastName() + System.lineSeparator() +
                            "Departure: " + booking.estDepartureTime() + System.lineSeparator() +
                            "Arrival: " + booking.estArrivalTime() + System.lineSeparator();
            Files.createDirectories(out.getParent());
            Files.writeString(
                    out,
                    body,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        } catch (Exception ignored) {
        }
    }
}