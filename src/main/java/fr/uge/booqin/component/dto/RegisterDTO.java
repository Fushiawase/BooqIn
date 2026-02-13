package fr.uge.booqin.component.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RegisterDTO(
        @JsonProperty("username") String username,
        @JsonProperty("firstName") String firstName,
        @JsonProperty("lastName") String lastName,
        @JsonProperty("email") String email,
        @JsonProperty("address") AddressDTO address,
        @JsonProperty("password") String password
) {

    public RegisterDTO() {
        this(null, null, null, null, new AddressDTO(), null);
    }
}
