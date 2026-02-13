package fr.uge.booqin.component.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;

public record CredentialRequest(
        @JsonProperty String username,
        @JsonProperty String password) {

    public CredentialRequest {
        Objects.requireNonNull(username);
        Objects.requireNonNull(password);
    }

}
