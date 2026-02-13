package fr.uge.booqin.component;

import fr.uge.booqin.component.dto.RegisterDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.util.Objects;

public record User(@NotBlank @Size(max = 50) String username, @NotBlank @Size(max = 50) String firstName,
                   @NotBlank @Size(max = 50) String lastName, @NotBlank @Email @Size(max = 50) String email,
                   @Valid Address address) {
    public User {
        Objects.requireNonNull(username);
        Objects.requireNonNull(firstName);
        Objects.requireNonNull(lastName);
        Objects.requireNonNull(email);
    }

    public User(RegisterDTO dto){
        this(dto.username(), dto.firstName(), dto.lastName(), dto.email(), new Address(dto.address()));
    }
}
