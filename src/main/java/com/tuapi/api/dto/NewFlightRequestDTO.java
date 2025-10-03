package com.tuapi.api.dto;

public record NewFlightRequestDTO(
        String airlineName,
        String flightNumber,
        String estDepartureTime,
        String estArrivalTime,
        Integer availableSeats
) {}