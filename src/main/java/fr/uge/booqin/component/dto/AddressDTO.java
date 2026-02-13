package fr.uge.booqin.component.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AddressDTO(
        @JsonProperty("streetName") String streetName,
        @JsonProperty("streetNumber") int streetNumber,
        @JsonProperty("cityName") String cityName,
        @JsonProperty("postCode") int postCode
)
{
    public AddressDTO(){
        this(null, 0, null, 0);
    }
}
