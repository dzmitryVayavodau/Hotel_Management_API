package by.voevodov.ws.hotels.controller;


import by.voevodov.ws.hotels.dto.CreateHotelDto;
import by.voevodov.ws.hotels.dto.HotelBriefDto;
import by.voevodov.ws.hotels.dto.HotelDetailDto;
import by.voevodov.ws.hotels.service.HotelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/property-view")
@RequiredArgsConstructor
@Tag(name = "Hotel Management", description = "APIs for managing hotels")
public class HotelController {

    private final HotelService hotelService;

    @GetMapping("/hotels")
    @Operation(summary = "Get all hotels", description = "Returns a list of all hotels with brief information")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    public ResponseEntity<List<HotelBriefDto>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }

    @GetMapping("/hotels/{id}")
    @Operation(summary = "Get hotel by ID", description = "Returns detailed information about a specific hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved hotel"),
            @ApiResponse(responseCode = "404", description = "Hotel not found")
    })
    public ResponseEntity<HotelDetailDto> getHotelById(
            @Parameter(description = "Hotel ID", required = true)
            @PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotelById(id));
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels", description = "Search hotels by various criteria")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved search results")
    public ResponseEntity<List<HotelBriefDto>> searchHotels(
            @Parameter(description = "Hotel name")
            @RequestParam(required = false) String name,
            @Parameter(description = "Hotel brand")
            @RequestParam(required = false) String brand,
            @Parameter(description = "City")
            @RequestParam(required = false) String city,
            @Parameter(description = "Country")
            @RequestParam(required = false) String country,
            @Parameter(description = "Amenities")
            @RequestParam(required = false) List<String> amenities) {
        return ResponseEntity.ok(hotelService.searchHotels(name, brand, city, country, amenities));
    }

    @PostMapping("/hotels")
    @Operation(summary = "Create new hotel", description = "Creates a new hotel with the provided information")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Hotel successfully created"),
            @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<HotelBriefDto> createHotel(
            @Parameter(description = "Hotel data", required = true)
            @Valid @RequestBody CreateHotelDto createHotelDto) {
        HotelBriefDto createdHotel = hotelService.createHotel(createHotelDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdHotel);
    }

    @PostMapping("/hotels/{id}/amenities")
    @Operation(summary = "Add amenities to hotel", description = "Adds a list of amenities to an existing hotel")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Amenities successfully added"),
            @ApiResponse(responseCode = "404", description = "Hotel not found")
    })
    public ResponseEntity<Void> addAmenities(
            @Parameter(description = "Hotel ID", required = true)
            @PathVariable Long id,
            @Parameter(description = "List of amenities", required = true)
            @RequestBody List<String> amenities) {
        hotelService.addAmenitiesToHotel(id, amenities);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/histogram/{param}")
    @Operation(summary = "Get histogram", description = "Returns count of hotels grouped by specified parameter")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Successfully retrieved histogram"),
            @ApiResponse(responseCode = "400", description = "Invalid parameter")
    })
    public ResponseEntity<Map<String, Long>> getHistogram(
            @Parameter(description = "Parameter to group by (brand, city, country, amenities)", required = true)
            @PathVariable String param) {
        return ResponseEntity.ok(hotelService.getHistogram(param));
    }
}

