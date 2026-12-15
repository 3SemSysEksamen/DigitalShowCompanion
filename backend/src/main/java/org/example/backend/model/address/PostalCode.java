package org.example.backend.model.address;

import jakarta.persistence.*;

@Entity
@Table(name = "postal_code")
public class PostalCode {

    @EmbeddedId
    private PostalCodeId id;

    @MapsId("countryCode")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "country_code")
    private Country country;

    @Column(nullable = false, length = 100)
    private String city;

    protected PostalCode() {}

    public PostalCode(Country country, String postalCode, String city) {
        this.id = new PostalCodeId(country.getCountryCode(), postalCode);
        this.country = country;
        this.city = city;
    }

    public PostalCodeId getId() {
        return id;
    }

    public Country getCountry() {
        return country;
    }

    public String getPostalCodeName() {
        return id.postalCode();
    }

    public String getCity() {
        return city;
    }
}
