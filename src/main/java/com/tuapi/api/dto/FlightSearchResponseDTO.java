package com.tuapi.api.dto;

import java.util.List;

public record FlightSearchResponseDTO(
        List<FlightItemDTO> items
) {}