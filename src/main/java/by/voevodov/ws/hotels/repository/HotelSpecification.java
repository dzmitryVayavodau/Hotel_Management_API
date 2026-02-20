package by.voevodov.ws.hotels.repository;

import by.voevodov.ws.hotels.entity.Amenity;
import by.voevodov.ws.hotels.entity.Hotel;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class HotelSpecification {

    public static Specification<Hotel> filterBy(String name, String brand, String city, String country, List<String> amenities) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (name != null && !name.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("name")),
                        "%" + name.toLowerCase() + "%"
                ));
            }

            if (brand != null && !brand.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("brand")),
                        "%" + brand.toLowerCase() + "%"
                ));
            }

            if (city != null && !city.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address").get("city")),
                        "%" + city.toLowerCase() + "%"
                ));
            }

            if (country != null && !country.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("address").get("country")),
                        "%" + country.toLowerCase() + "%"
                ));
            }

            if (amenities != null && !amenities.isEmpty()) {
                for (String amenityName : amenities) {
                    Join<Hotel, Amenity> amenityJoin = root.join("amenities");
                    predicates.add(criteriaBuilder.equal(
                            criteriaBuilder.lower(amenityJoin.get("name")),
                            amenityName.toLowerCase()
                    ));
                }
                query.distinct(true);
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}