package by.voevodov.ws.hotels.repository;

import by.voevodov.ws.hotels.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long>, JpaSpecificationExecutor<Hotel> {

    @Query("SELECT h.brand as key, COUNT(h) as value FROM Hotel h GROUP BY h.brand")
    List<HistogramEntry> countByBrand();

    @Query("SELECT h.address.city as key, COUNT(h) as value FROM Hotel h WHERE h.address.city IS NOT NULL GROUP BY h.address.city")
    List<HistogramEntry> countByCity();

    @Query("SELECT h.address.country as key, COUNT(h) as value FROM Hotel h WHERE h.address.country IS NOT NULL GROUP BY h.address.country")
    List<HistogramEntry> countByCountry();

    @Query("SELECT a.name as key, COUNT(h) as value FROM Hotel h JOIN h.amenities a GROUP BY a.name")
    List<HistogramEntry> countByAmenities();
}