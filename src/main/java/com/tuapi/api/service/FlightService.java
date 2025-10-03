package com.tuapi.api.service;

import com.tuapi.api.dto.NewFlightRequestDTO;
import com.tuapi.api.dto.NewIdDTO;
import com.tuapi.api.util.DateParser;
import com.tuapi.api.util.Validators;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FlightService {
    private final Map<String, Map<String,Object>> flightsById = new LinkedHashMap<>();
    private final Set<String> flightNumbers = new HashSet<>();

    public NewIdDTO create(NewFlightRequestDTO dto) {
        if (dto == null ||
                dto.airlineName() == null ||
                dto.flightNumber() == null ||
                dto.estDepartureTime() == null ||
                dto.estArrivalTime() == null ||
                dto.availableSeats() == null) {
            throw new IllegalArgumentException("missing fields");
        }
        if (!Validators.FLIGHT.matcher(dto.flightNumber()).matches()) {
            throw new IllegalArgumentException("bad flight number");
        }
        if (dto.availableSeats() <= 0) {
            throw new IllegalArgumentException("availableSeats must be > 0");
        }
        Instant dep = DateParser.parseInput(dto.estDepartureTime());
        Instant arr = DateParser.parseInput(dto.estArrivalTime());
        if (!dep.isBefore(arr)) {
            throw new IllegalArgumentException("dep must be < arr");
        }
        if (flightNumbers.contains(dto.flightNumber())) {
            throw new IllegalArgumentException("duplicate flight number");
        }
        String id = UUID.randomUUID().toString();
        Map<String,Object> row = new LinkedHashMap<>();
        row.put("id", id);
        row.put("airlineName", dto.airlineName());
        row.put("flightNumber", dto.flightNumber());
        row.put("estDepartureTime", DateParser.toISO(dep));
        row.put("estArrivalTime", DateParser.toISO(arr));
        row.put("availableSeats", dto.availableSeats());

        flightsById.put(id, row);
        flightNumbers.add(dto.flightNumber());
        return new NewIdDTO(id);
    }
    public void deleteAll() {
        flightsById.clear();
        flightNumbers.clear();
    }
    public Map<String,Object> findById(String id) {
        return flightsById.get(id);
    }
    public List<Map<String,Object>> search(String flightNumber, String airlineName,
                                           Instant from, Instant to) {
        return flightsById.values().stream().filter(row -> {
            boolean ok = true;
            if (flightNumber != null && !flightNumber.isBlank()) {
                String fn = (String) row.get("flightNumber");
                ok &= fn.toUpperCase().contains(flightNumber.toUpperCase());
            }
            if (airlineName != null && !airlineName.isBlank()) {
                String an = (String) row.get("airlineName");
                ok &= an.toUpperCase().contains(airlineName.toUpperCase());
            }
            if (from != null) {
                Instant dep = Instant.parse((String) row.get("estDepartureTime"));
                ok &= !dep.isBefore(from);
            }
            if (to != null) {
                Instant dep = Instant.parse((String) row.get("estDepartureTime"));
                ok &= !dep.isAfter(to);
            }
            return ok;
        }).collect(Collectors.toList());
    }
    public void decrementSeat(String id) {
        var row = flightsById.get(id);
        if (row == null) throw new IllegalArgumentException("flight not found");
        Integer seats = (Integer) row.get("availableSeats");
        if (seats == null || seats <= 0) throw new IllegalArgumentException("no seats");
        row.put("availableSeats", seats - 1);
    }
}