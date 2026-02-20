package by.voevodov.ws.hotels.mapper;

import by.voevodov.ws.hotels.dto.*;
import by.voevodov.ws.hotels.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class HotelMapper {

    public HotelBriefDto toHotelBriefDto(Hotel hotel) {
        return new HotelBriefDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getAddress() != null ? hotel.getAddress().toFormattedString() : null,
                hotel.getContacts() != null ? hotel.getContacts().getPhone() : null
        );
    }

    public HotelDetailDto toHotelDetailDto(Hotel hotel) {
        return new HotelDetailDto(
                hotel.getId(),
                hotel.getName(),
                hotel.getDescription(),
                hotel.getBrand(),
                toAddressDto(hotel.getAddress()),
                toContactsDto(hotel.getContacts()),
                toArrivalTimeDto(hotel.getArrivalTime()),
                toAmenityNames(hotel)
        );
    }

    public Hotel toHotel(CreateHotelDto dto) {
        return Hotel.builder()
                .name(dto.name())
                .description(dto.description())
                .brand(dto.brand())
                .address(toAddress(dto.address()))
                .contacts(toContacts(dto.contacts()))
                .arrivalTime(toArrivalTime(dto.arrivalTime()))
                .build();
    }

    private List<String> toAmenityNames(Hotel hotel) {
        if (hotel.getAmenities() == null || hotel.getAmenities().isEmpty()) {
            return List.of();
        }
        return hotel.getAmenities().stream()
                .map(Amenity::getName)
                .sorted()
                .toList();
    }

    private AddressDto toAddressDto(Address address) {
        if (address == null) return null;
        return new AddressDto(
                address.getHouseNumber(),
                address.getStreet(),
                address.getCity(),
                address.getCountry(),
                address.getPostCode()
        );
    }

    private Address toAddress(AddressDto dto) {
        if (dto == null) return null;
        return Address.builder()
                .houseNumber(dto.houseNumber())
                .street(dto.street())
                .city(dto.city())
                .country(dto.country())
                .postCode(dto.postCode())
                .build();
    }

    private ContactsDto toContactsDto(Contacts contacts) {
        if (contacts == null) return null;
        return new ContactsDto(
                contacts.getPhone(),
                contacts.getEmail()
        );
    }

    private Contacts toContacts(ContactsDto dto) {
        if (dto == null) return null;
        return Contacts.builder()
                .phone(dto.phone())
                .email(dto.email())
                .build();
    }

    private ArrivalTimeDto toArrivalTimeDto(ArrivalTime arrivalTime) {
        if (arrivalTime == null) return null;
        return new ArrivalTimeDto(
                arrivalTime.getCheckIn(),
                arrivalTime.getCheckOut()
        );
    }

    private ArrivalTime toArrivalTime(ArrivalTimeDto dto) {
        if (dto == null) return null;
        return ArrivalTime.builder()
                .checkIn(dto.checkIn())
                .checkOut(dto.checkOut())
                .build();
    }
}

