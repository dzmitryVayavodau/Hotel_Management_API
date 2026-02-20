package by.voevodov.ws.hotels.entity;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    private Integer houseNumber;
    private String street;
    private String city;
    private String country;
    private String postCode;

    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();
        if (houseNumber != null) {
            sb.append(houseNumber).append(" ");
        }
        if (street != null) {
            sb.append(street).append(", ");
        }
        if (city != null) {
            sb.append(city).append(", ");
        }
        if (postCode != null) {
            sb.append(postCode).append(", ");
        }
        if (country != null) {
            sb.append(country);
        }
        return sb.toString().replaceAll(", $", "");
    }
}