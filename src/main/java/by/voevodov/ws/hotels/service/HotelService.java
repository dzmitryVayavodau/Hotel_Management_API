package by.voevodov.ws.hotels.service;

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
import by.voevodov.ws.hotels.repository.HotelSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final AmenityRepository amenityRepository;
    private final HotelMapper hotelMapper;

    @Transactional(readOnly = true)
    public List<HotelBriefDto> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(hotelMapper::toHotelBriefDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public HotelDetailDto getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));
        return hotelMapper.toHotelDetailDto(hotel);
    }

    @Transactional(readOnly = true)
    public List<HotelBriefDto> searchHotels(String name, String brand, String city, String country, List<String> amenities) {
        return hotelRepository.findAll(HotelSpecification.filterBy(name, brand, city, country, amenities))
                .stream()
                .map(hotelMapper::toHotelBriefDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public HotelBriefDto createHotel(CreateHotelDto createHotelDto) {
        Hotel hotel = hotelMapper.toHotel(createHotelDto);
        Hotel savedHotel = hotelRepository.save(hotel);
        return hotelMapper.toHotelBriefDto(savedHotel);
    }

    @Transactional
    public void addAmenitiesToHotel(Long id, List<String> amenityNames) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));

        for (String amenityName : amenityNames) {
            // Найти существующую amenity по имени или создать новую
            Amenity amenity = amenityRepository.findByName(amenityName)
                    .orElseGet(() -> amenityRepository.save(
                            Amenity.builder().name(amenityName).build()
                    ));
            hotel.getAmenities().add(amenity);
        }

        hotelRepository.save(hotel);
    }

    @Transactional(readOnly = true)
    public Map<String, Long> getHistogram(String param) {
        List<HistogramEntry> entries = switch (param.toLowerCase()) {
            case "brand"     -> hotelRepository.countByBrand();
            case "city"      -> hotelRepository.countByCity();
            case "country"   -> hotelRepository.countByCountry();
            case "amenities" -> hotelRepository.countByAmenities();
            default -> throw new IllegalArgumentException(
                    "Invalid parameter: " + param + ". Valid parameters are: brand, city, country, amenities");
        };

        Map<String, Long> histogram = new LinkedHashMap<>();
        for (HistogramEntry entry : entries) {
            histogram.put(entry.getKey(), entry.getValue());
        }
        return histogram;
    }
}
