package com.tuapi.api.dto;

import java.util.List;

public record CreateManyFlightsDTO(
        List<NewFlightRequestDTO> inputs
) {}