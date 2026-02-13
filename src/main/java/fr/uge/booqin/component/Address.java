package fr.uge.booqin.component;

import fr.uge.booqin.component.dto.AddressDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Objects;

public record Address(@NotBlank @Size(max = 50) String streetName,

                      @Positive int streetNumber,

                      @NotBlank @Size(max = 50) String cityName,

                      @Positive int postCode) {
    public Address {
        Objects.requireNonNull(streetName);
        Objects.requireNonNull(cityName);
    }

    public Address(AddressDTO addressDTO){
        this(addressDTO.streetName(), addressDTO.streetNumber(), addressDTO.cityName(), addressDTO.postCode());
    }
}
