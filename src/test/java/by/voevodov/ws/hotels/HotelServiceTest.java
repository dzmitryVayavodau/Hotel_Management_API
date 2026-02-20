package by.voevodov.ws.hotels;

import by.voevodov.ws.hotels.dto.CreateHotelDto;
import by.voevodov.ws.hotels.dto.HotelBriefDto;
import by.voevodov.ws.hotels.dto.HotelDetailDto;
import by.voevodov.ws.hotels.entity.Amenity;
import by.voevodov.ws.hotels.entity.Hotel;
import by.voevodov.ws.hotels.exception.HotelNotFoundException;
import by.voevodov.ws.hotels.mapper.HotelMapper;
import by.voevodov.ws.hotels.repository.AmenityRepository;
import by.voevodov.ws.hotels.repository.HistogramEntry;
import by.voevodov.ws.hotels.repository.HotelRepository;
import by.voevodov.ws.hotels.service.HotelService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @Mock
    private AmenityRepository amenityRepository;

    @Mock
    private HotelMapper hotelMapper;

    @InjectMocks
    private HotelService hotelService;

    private Hotel hotel;
    private HotelBriefDto hotelBriefDto;
    private HotelDetailDto hotelDetailDto;
    private Amenity poolAmenity;
    private Amenity gymAmenity;

    @BeforeEach
    void setUp() {
        hotel = Hotel.builder()
                .id(1L)
                .name("Test Hotel")
                .brand("Test Brand")
                .amenities(new HashSet<>())
                .build();

        hotelBriefDto = new HotelBriefDto(
                1L,
                "Test Hotel",
                null,
                null,
                null
        );

        hotelDetailDto = new HotelDetailDto(
                1L,
                "Test Hotel",
                null,
                "Test Brand",
                null,
                null,
                null,
                List.of()
        );

        poolAmenity = Amenity.builder()
                .id(1L)
                .name("Pool")
                .build();

        gymAmenity = Amenity.builder()
                .id(2L)
                .name("Gym")
                .build();
    }

    @Test
    void testGetAllHotels() {
        when(hotelRepository.findAll()).thenReturn(Collections.singletonList(hotel));
        when(hotelMapper.toHotelBriefDto(hotel)).thenReturn(hotelBriefDto);

        List<HotelBriefDto> results = hotelService.getAllHotels();

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("Test Hotel", results.get(0).name());
        verify(hotelRepository, times(1)).findAll();
    }

    @Test
    void testGetHotelById() {
        when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));
        when(hotelMapper.toHotelDetailDto(hotel)).thenReturn(hotelDetailDto);

        HotelDetailDto result = hotelService.getHotelById(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Test Hotel", result.name());
        verify(hotelRepository, times(1)).findById(1L);
    }

    @Test
    void testGetHotelByIdNotFound() {
        when(hotelRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> {
            hotelService.getHotelById(999L);
        });

        verify(hotelRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateHotel() {
        CreateHotelDto createDto = new CreateHotelDto(
                "New Hotel",
                null,
                "New Brand",
                null,
                null,
                null
        );

        when(hotelMapper.toHotel(createDto)).thenReturn(hotel);
        when(hotelRepository.save(hotel)).thenReturn(hotel);
        when(hotelMapper.toHotelBriefDto(hotel)).thenReturn(hotelBriefDto);

        HotelBriefDto result = hotelService.createHotel(createDto);

        assertNotNull(result);
        verify(hotelRepository, times(1)).save(hotel);
    }

    @Test
    void testAddAmenitiesToHotel() {
        List<String> amenityNames = Arrays.asList("Pool", "Gym");

        when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));
        when(amenityRepository.findByName("Pool")).thenReturn(Optional.of(poolAmenity));
        when(amenityRepository.findByName("Gym")).thenReturn(Optional.of(gymAmenity));
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        hotelService.addAmenitiesToHotel(1L, amenityNames);

        assertEquals(2, hotel.getAmenities().size());
        assertTrue(hotel.getAmenities().contains(poolAmenity));
        assertTrue(hotel.getAmenities().contains(gymAmenity));
        verify(hotelRepository, times(1)).save(hotel);
        verify(amenityRepository, times(1)).findByName("Pool");
        verify(amenityRepository, times(1)).findByName("Gym");
    }

    @Test
    void testAddAmenitiesToHotel_CreatesNewAmenities() {
        List<String> amenityNames = Arrays.asList("Spa");
        Amenity spaAmenity = Amenity.builder().id(3L).name("Spa").build();

        when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));
        when(amenityRepository.findByName("Spa")).thenReturn(Optional.empty());
        when(amenityRepository.save(any(Amenity.class))).thenReturn(spaAmenity);
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        hotelService.addAmenitiesToHotel(1L, amenityNames);

        assertEquals(1, hotel.getAmenities().size());
        verify(amenityRepository, times(1)).findByName("Spa");
        verify(amenityRepository, times(1)).save(any(Amenity.class));
        verify(hotelRepository, times(1)).save(hotel);
    }

    @Test
    void testAddAmenitiesToNonExistentHotel() {
        List<String> amenities = Arrays.asList("Pool");
        when(hotelRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HotelNotFoundException.class, () -> {
            hotelService.addAmenitiesToHotel(999L, amenities);
        });
    }

    @Test
    void testAddAmenitiesNoDuplicates() {
        hotel.getAmenities().add(poolAmenity);  // Amenity уже есть
        List<String> amenityNames = Arrays.asList("Pool", "Gym");

        when(hotelRepository.findById(1L)).thenReturn(Optional.of(hotel));
        when(amenityRepository.findByName("Pool")).thenReturn(Optional.of(poolAmenity));
        when(amenityRepository.findByName("Gym")).thenReturn(Optional.of(gymAmenity));
        when(hotelRepository.save(hotel)).thenReturn(hotel);

        hotelService.addAmenitiesToHotel(1L, amenityNames);

        // Set автоматически не добавит дубликат poolAmenity (по equals/hashCode)
        assertEquals(2, hotel.getAmenities().size());
        assertTrue(hotel.getAmenities().contains(poolAmenity));
        assertTrue(hotel.getAmenities().contains(gymAmenity));
    }

    @Test
    void testGetHistogramBrand() {
        HistogramEntry entry = mock(HistogramEntry.class);
        when(entry.getKey()).thenReturn("Hilton");
        when(entry.getValue()).thenReturn(5L);
        when(hotelRepository.countByBrand()).thenReturn(List.of(entry));

        Map<String, Long> histogram = hotelService.getHistogram("brand");

        assertNotNull(histogram);
        assertEquals(5L, histogram.get("Hilton"));
        verify(hotelRepository, times(1)).countByBrand();
    }

    @Test
    void testGetHistogramCity() {
        HistogramEntry entry = mock(HistogramEntry.class);
        when(entry.getKey()).thenReturn("Minsk");
        when(entry.getValue()).thenReturn(3L);
        when(hotelRepository.countByCity()).thenReturn(List.of(entry));

        Map<String, Long> histogram = hotelService.getHistogram("city");

        assertNotNull(histogram);
        assertEquals(3L, histogram.get("Minsk"));
        verify(hotelRepository, times(1)).countByCity();
    }

    @Test
    void testGetHistogramCountry() {
        HistogramEntry entry = mock(HistogramEntry.class);
        when(entry.getKey()).thenReturn("Belarus");
        when(entry.getValue()).thenReturn(2L);
        when(hotelRepository.countByCountry()).thenReturn(List.of(entry));

        Map<String, Long> histogram = hotelService.getHistogram("country");

        assertNotNull(histogram);
        assertEquals(2L, histogram.get("Belarus"));
        verify(hotelRepository, times(1)).countByCountry();
    }

    @Test
    void testGetHistogramAmenities() {
        HistogramEntry entry = mock(HistogramEntry.class);
        when(entry.getKey()).thenReturn("Free WiFi");
        when(entry.getValue()).thenReturn(10L);
        when(hotelRepository.countByAmenities()).thenReturn(List.of(entry));

        Map<String, Long> histogram = hotelService.getHistogram("amenities");

        assertNotNull(histogram);
        assertEquals(10L, histogram.get("Free WiFi"));
        verify(hotelRepository, times(1)).countByAmenities();
    }

    @Test
    void testGetHistogramInvalidParameter() {
        assertThrows(IllegalArgumentException.class, () -> {
            hotelService.getHistogram("invalid");
        });
    }
}