package fr.uge.booqin.converter;

import fr.uge.booqin.component.User;
import fr.uge.booqin.data.user.DBUser;
import org.hibernate.Hibernate;
import org.springframework.security.crypto.bcrypt.BCrypt;

import java.util.Objects;

public final class UserConverter {

    public static DBUser convert(User user) {
        Objects.requireNonNull(user);
        return new DBUser(user.username(), user.firstName(), user.lastName(), user.email(), AddressConverter.convert(user.address()));
    }

    public static User convert(DBUser user) {
        Objects.requireNonNull(user);
        return new User(user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                Hibernate.isInitialized(user.getAddress()) ? AddressConverter.convert(user.getAddress()) : null);
    }

//    public static User convert(DBUser user) {
//        Objects.requireNonNull(user);
//        return new User(user.getUsername(),
//                user.getFirstName(),
//                user.getLastName(),
//                user.getEmail(),
//                Hibernate.isInitialized(user.getAddress()) ? AddressConverter.convert(user.getAddress()) : null,
//                user.getPassword());
//    }
}
