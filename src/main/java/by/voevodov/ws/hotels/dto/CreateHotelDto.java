package by.voevodov.ws.hotels.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateHotelDto(
        @NotBlank(message = "Name is required")
        String name,

        String description,

        @NotBlank(message = "Brand is required")
        String brand,

        @NotNull(message = "Address is required")
        @Valid
        AddressDto address,

        @NotNull(message = "Contacts are required")
        @Valid
        ContactsDto contacts,

        @NotNull(message = "Arrival time is required")
        @Valid
        ArrivalTimeDto arrivalTime
) {
}