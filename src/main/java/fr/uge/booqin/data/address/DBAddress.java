package fr.uge.booqin.data.address;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DBAddress {
    @Id
    @GeneratedValue
    private Long id;

    @Column(name = "street_name", nullable = false)
    private String streetName;

    @Column(name = "street_number", nullable = false)
    private int streetNumber;

    @Column(name = "city_name", nullable = false)
    private String cityName;

    @Column(name="post_code", nullable = false)
    private int postCode;

    @Version
    Long version;

    public DBAddress() {
    }

    public DBAddress(String streetName, int streetNumber, String cityName, int postCode) {
        this.streetName = Objects.requireNonNull(streetName);
        if(streetNumber <= 0) {
            throw new IllegalArgumentException();
        }
        this.streetNumber = streetNumber;
        this.cityName = Objects.requireNonNull(cityName);
        if(postCode <= 0) {
            throw new IllegalArgumentException();
        }
        this.postCode = postCode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = Objects.requireNonNull(id);
    }

    public String getStreetName() {
        return streetName;
    }

    public void setStreetName(String streetName) {
        this.streetName = Objects.requireNonNull(streetName);
    }

    public int getStreetNumber() {
        return streetNumber;
    }

    public void setStreetNumber(int streetNumber) {
        if(streetNumber <= 0) {
            throw new IllegalArgumentException();
        }
        this.streetNumber = streetNumber;
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = Objects.requireNonNull(cityName);
    }

    public int getPostCode() {
        return postCode;
    }

    public void setPostCode(int postCode) {
        if(postCode <= 0) {
            throw new IllegalArgumentException();
        }
        this.postCode = postCode;
    }
}
