package com.tuapi.api.dto;

public record BookingDTO(
        String id,
        String bookingDate,
        String flightId,
        String flightNumber,
        String customerId,
        String customerFirstName,
        String customerLastName,
        String estDepartureTime,
        String estArrivalTime
) {}