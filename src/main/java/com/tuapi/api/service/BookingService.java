package com.tuapi.api.service;

import com.tuapi.api.dto.BookingDTO;
import com.tuapi.api.util.DateParser;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class BookingService {
    private final Map<String, Map<String,Object>> bookingsById = new LinkedHashMap<>();
    private final Map<String, List<String>> bookingsByCustomer = new HashMap<>();

    public String createBooking(String customerId,
                                String customerFirstName,
                                String customerLastName,
                                Map<String,Object> flightRow) {
        String bookingId = UUID.randomUUID().toString();
        String bookingDate = DateParser.toISO(Instant.now());
        Map<String,Object> row = new LinkedHashMap<>();
        row.put("id", bookingId);
        row.put("bookingDate", bookingDate);
        row.put("flightId", (String) flightRow.get("id"));
        row.put("flightNumber", (String) flightRow.get("flightNumber"));
        row.put("customerId", customerId);
        row.put("customerFirstName", customerFirstName);
        row.put("customerLastName", customerLastName);
        row.put("estDepartureTime", (String) flightRow.get("estDepartureTime"));
        row.put("estArrivalTime", (String) flightRow.get("estArrivalTime"));
        bookingsById.put(bookingId, row);
        bookingsByCustomer.computeIfAbsent(customerId, k -> new ArrayList<>()).add(bookingId);
        return bookingId;
    }
    public BookingDTO getBooking(String id) {
        var row = bookingsById.get(id);
        if (row == null) return null;
        return new BookingDTO(
                (String) row.get("id"),
                (String) row.get("bookingDate"),
                (String) row.get("flightId"),
                (String) row.get("flightNumber"),
                (String) row.get("customerId"),
                (String) row.get("customerFirstName"),
                (String) row.get("customerLastName"),
                (String) row.get("estDepartureTime"),
                (String) row.get("estArrivalTime")
        );
    }
    public List<BookingDTO> getByCustomer(String customerId) {
        var ids = bookingsByCustomer.getOrDefault(customerId, List.of());
        List<BookingDTO> out = new ArrayList<>();
        for (String id : ids) {
            var dto = getBooking(id);
            if (dto != null) out.add(dto);
        }
        return out;
    }
    public void deleteAll() {
        bookingsById.clear();
        bookingsByCustomer.clear();
    }
}