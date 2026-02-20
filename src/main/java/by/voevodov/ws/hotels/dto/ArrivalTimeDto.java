package by.voevodov.ws.hotels.dto;

import jakarta.validation.constraints.NotBlank;

public record ArrivalTimeDto(
        @NotBlank(message = "Check-in time is required")
        String checkIn,

        String checkOut
) {
}
