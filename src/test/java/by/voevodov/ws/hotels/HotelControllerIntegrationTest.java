package by.voevodov.ws.hotels;

import by.voevodov.ws.hotels.dto.*;
import by.voevodov.ws.hotels.entity.Amenity;
import by.voevodov.ws.hotels.entity.Hotel;
import by.voevodov.ws.hotels.repository.AmenityRepository;
import by.voevodov.ws.hotels.repository.HotelRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;

/**
 * End-to-End интеграционные тесты
 * Проверяют полный цикл: Controller → Service → Repository → Database
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class HotelE2EIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private HotelRepository hotelRepository;

    @Autowired
    private AmenityRepository amenityRepository;

    @Test
    void testCompleteHotelLifecycle() throws Exception {

        CreateHotelDto createDto = new CreateHotelDto(
                "Radisson Blu Hotel",
                "Modern 5-star hotel in the city center",
                "Radisson",
                new AddressDto(15, "Independence Avenue", "Minsk", "Belarus", "220030"),
                new ContactsDto("+375 17 229-90-00", "info@radisson.com"),
                new ArrivalTimeDto("14:00", "12:00")
        );

        MvcResult createResult = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Radisson Blu Hotel"))
                .andReturn();

        String responseBody = createResult.getResponse().getContentAsString();
        HotelBriefDto createdHotel = objectMapper.readValue(responseBody, HotelBriefDto.class);
        Long hotelId = createdHotel.id();

        Optional<Hotel> hotelInDb = hotelRepository.findById(hotelId);
        assertTrue(hotelInDb.isPresent());
        assertEquals("Radisson Blu Hotel", hotelInDb.get().getName());
        assertEquals("Radisson", hotelInDb.get().getBrand());

        List<String> amenities = Arrays.asList("Free WiFi", "Swimming pool", "Spa", "Gym");
        mockMvc.perform(post("/property-view/hotels/" + hotelId + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(amenities)))
                .andExpect(status().isNoContent());

        Hotel updatedHotel = hotelRepository.findById(hotelId).orElseThrow();
        assertEquals(4, updatedHotel.getAmenities().size());

        Optional<Amenity> wifiAmenity = amenityRepository.findByName("Free WiFi");
        assertTrue(wifiAmenity.isPresent());

        mockMvc.perform(get("/property-view/hotels/" + hotelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(hotelId))
                .andExpect(jsonPath("$.name").value("Radisson Blu Hotel"))
                .andExpect(jsonPath("$.brand").value("Radisson"))
                .andExpect(jsonPath("$.address.city").value("Minsk"))
                .andExpect(jsonPath("$.contacts.phone").value("+375 17 229-90-00"))
                .andExpect(jsonPath("$.amenities", hasSize(4)))
                .andExpect(jsonPath("$.amenities", hasItem("Free WiFi")))
                .andExpect(jsonPath("$.amenities", hasItem("Swimming pool")));

        mockMvc.perform(get("/property-view/search")
                        .param("city", "Minsk"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + hotelId + ")]").exists());

        mockMvc.perform(get("/property-view/search")
                        .param("brand", "Radisson"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + hotelId + ")]").exists());

        mockMvc.perform(get("/property-view/search")
                        .param("amenities", "Spa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + hotelId + ")]").exists());

        mockMvc.perform(get("/property-view/histogram/brand"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Radisson").value(greaterThanOrEqualTo(1)));

        mockMvc.perform(get("/property-view/histogram/amenities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['Free WiFi']").value(greaterThanOrEqualTo(1)));
    }

    @Test
    void testSearchWithMultipleCriteria() throws Exception {

        mockMvc.perform(get("/property-view/search")
                        .param("city", "Minsk")
                        .param("brand", "Hilton")
                        .param("amenities", "Free WiFi"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].name").exists());
    }

    @Test
    void testAmenityReuse() throws Exception {

        CreateHotelDto hotel1 = new CreateHotelDto(
                "Hotel A",
                "Description A",
                "Brand A",
                new AddressDto(1, "Street A", "City A", "Country A", "11111"),
                new ContactsDto("+1111111111", "a@test.com"),
                new ArrivalTimeDto("14:00", "12:00")
        );

        MvcResult result1 = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel1)))
                .andExpect(status().isCreated())
                .andReturn();

        Long hotelId1 = objectMapper.readValue(
                result1.getResponse().getContentAsString(),
                HotelBriefDto.class
        ).id();

        mockMvc.perform(post("/property-view/hotels/" + hotelId1 + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of("Sauna"))))
                .andExpect(status().isNoContent());

        CreateHotelDto hotel2 = new CreateHotelDto(
                "Hotel B",
                "Description B",
                "Brand B",
                new AddressDto(2, "Street B", "City B", "Country B", "22222"),
                new ContactsDto("+2222222222", "b@test.com"),
                new ArrivalTimeDto("15:00", "11:00")
        );

        MvcResult result2 = mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(hotel2)))
                .andExpect(status().isCreated())
                .andReturn();

        Long hotelId2 = objectMapper.readValue(
                result2.getResponse().getContentAsString(),
                HotelBriefDto.class
        ).id();

        mockMvc.perform(post("/property-view/hotels/" + hotelId2 + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(List.of("Sauna"))))
                .andExpect(status().isNoContent());

        List<Amenity> saunaAmenities = amenityRepository.findAll().stream()
                .filter(a -> a.getName().equals("Sauna"))
                .toList();

        assertEquals(1, saunaAmenities.size(), "В справочнике должна быть только одна Sauna");

        Hotel dbHotel1 = hotelRepository.findById(hotelId1).orElseThrow();
        Hotel dbHotel2 = hotelRepository.findById(hotelId2).orElseThrow();

        Amenity saunaFromHotel1 = dbHotel1.getAmenities().stream()
                .filter(a -> a.getName().equals("Sauna"))
                .findFirst()
                .orElseThrow();

        Amenity saunaFromHotel2 = dbHotel2.getAmenities().stream()
                .filter(a -> a.getName().equals("Sauna"))
                .findFirst()
                .orElseThrow();

        assertEquals(saunaFromHotel1.getId(), saunaFromHotel2.getId(),
                "Оба отеля должны ссылаться на один и тот же объект Amenity");
    }

    @Test
    void testValidationErrors() throws Exception {
        CreateHotelDto invalidName = new CreateHotelDto(
                "",  // Пустое
                "Description",
                "Brand",
                new AddressDto(1, "Street", "City", "Country", "12345"),
                new ContactsDto("+1234567890", "test@test.com"),
                new ArrivalTimeDto("14:00", "12:00")
        );

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidName)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.name").exists());

        CreateHotelDto invalidEmail = new CreateHotelDto(
                "Hotel Name",
                "Description",
                "Brand",
                new AddressDto(1, "Street", "City", "Country", "12345"),
                new ContactsDto("+1234567890", "invalid-email"),  // Невалидный email
                new ArrivalTimeDto("14:00", "12:00")
        );

        mockMvc.perform(post("/property-view/hotels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidEmail)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors['contacts.email']").exists());
    }

    @Test
    void testConcurrentAmenityAddition() throws Exception {
        Long hotelId = 1L;  // Существующий отель из тестовых данных

        List<String> amenities1 = List.of("Rooftop Bar", "Bike Rental");
        List<String> amenities2 = List.of("Rooftop Bar", "Car Rental");  // Rooftop Bar повторяется

        mockMvc.perform(post("/property-view/hotels/" + hotelId + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(amenities1)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/property-view/hotels/" + hotelId + "/amenities")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(amenities2)))
                .andExpect(status().isNoContent());

        Hotel hotel = hotelRepository.findById(hotelId).orElseThrow();
        long rooftopBarCount = hotel.getAmenities().stream()
                .filter(a -> a.getName().equals("Rooftop Bar"))
                .count();

        assertEquals(1, rooftopBarCount, "Rooftop Bar должен быть добавлен только один раз");
    }
}
