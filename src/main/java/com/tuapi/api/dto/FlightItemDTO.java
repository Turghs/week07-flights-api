// FlightItemDTO.java
package com.tuapi.api.dto;
public record FlightItemDTO(
        String id, String airlineName, String flightNumber,
        String estDepartureTime, String estArrivalTime, Integer availableSeats
) {}
