package fr.uge.booqin.application;

import fr.uge.booqin.component.*;
import fr.uge.booqin.component.dto.RegisterDTO;
import fr.uge.booqin.converter.BasketConverter;
import fr.uge.booqin.converter.BookInstanceConverter;
import fr.uge.booqin.converter.GenreConverter;
import fr.uge.booqin.converter.UserConverter;
import fr.uge.booqin.data.address.DBAddressService;
import fr.uge.booqin.data.book.DBBookService;
import fr.uge.booqin.data.genre.DBGenreService;
import fr.uge.booqin.data.lending.DBLendingService;
import fr.uge.booqin.data.user.DBUserService;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final DBUserService dbUserService;
    private final DBAddressService dbAddressService;
    private final DBGenreService dbGenreService;
    private final DBLendingService dbLendingService;
    private final DBBookService dbBookService;

    public UserService(DBUserService dbUserService, DBAddressService dbAddressService, DBGenreService dbGenreService, DBLendingService dbLendingService, DBBookService dbBookService) {
        this.dbUserService = Objects.requireNonNull(dbUserService);
        this.dbAddressService = Objects.requireNonNull(dbAddressService);
        this.dbGenreService = Objects.requireNonNull(dbGenreService);
        this.dbLendingService = Objects.requireNonNull(dbLendingService);
        this.dbBookService = Objects.requireNonNull(dbBookService);
    }

    public Optional<User> getUserByName(String username) {
        return dbUserService.getUserByName(Objects.requireNonNull(username)).map(UserConverter::convert);
    }

    public Optional<User> getUserByNameWithAddress(String username){
        return dbUserService.getUserByNameWithAddress(Objects.requireNonNull(username)).map(UserConverter::convert);
    }

    public Optional<Basket> getBasketOfUser(String username){
        return dbUserService.getBasketOfUser(username).map(BasketConverter::convert);
    }

    public Optional<User> register(RegisterDTO register) {
        Objects.requireNonNull(register);
        var user = new User(register);
        var dbUser = UserConverter.convert(Objects.requireNonNull(user));
        dbUser.setPassword(BCrypt.hashpw(register.password(), BCrypt.gensalt()));
        dbAddressService.save(dbUser.getAddress());
        return dbUserService.register(dbUser).map(UserConverter::convert);
    }

    public String getStripeAccountFromUsername(String username) {
        Objects.requireNonNull(username);
        return dbUserService.getUserByName(username).orElseThrow().getStripeAccountId();
    }

    public Optional<User> patchUser(String username, UserPatch userToPatch) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(userToPatch);
        return dbUserService.getUserByName(username).map(dbUser -> {
            if (userToPatch.firstName() != null) {
                dbUser.setFirstName(userToPatch.firstName());
            }
            if (userToPatch.lastName() != null) {
                dbUser.setLastName(userToPatch.lastName());
            }
            if (userToPatch.email() != null) {
                dbUser.setEmail(userToPatch.email());
            }
            var updated = dbUserService.register(dbUser).orElseThrow(AssertionError::new);

            return UserConverter.convert(updated);
        });
    }

    public Optional<Genre> selectGenre(User registeredUser, Genre newGenre) {
        Objects.requireNonNull(registeredUser);
        Objects.requireNonNull(newGenre);
        var dbNewGenre = dbGenreService.getGenre(GenreConverter.convert(newGenre));
        if (dbNewGenre.isEmpty()) {
            return Optional.empty();
        }
        return dbUserService.addGenre(UserConverter.convert(registeredUser), dbNewGenre.orElseThrow(AssertionError::new)).map(GenreConverter::convert);
    }

    public Optional<Genre> unselectGenre(User registeredUser, Genre genreToRemove) {
        Objects.requireNonNull(registeredUser);
        Objects.requireNonNull(genreToRemove);

        var dbNewGenre = dbGenreService.getGenre(GenreConverter.convert(genreToRemove));
        if (dbNewGenre.isEmpty()) {
            return Optional.empty();
        }
        return dbUserService.addGenre(UserConverter.convert(registeredUser), dbNewGenre.orElseThrow(AssertionError::new)).map(GenreConverter::convert);
    }

    public Set<Genre> getSelectedGenres(User user) {
        return dbUserService.getSelectedGenres(UserConverter.convert(Objects.requireNonNull(user))).stream().map(GenreConverter::convert).collect(Collectors.toUnmodifiableSet());
    }

    @Transactional
    public Basket confirmBasket(User user) {
        Objects.requireNonNull(user);
        return BasketConverter.convert(dbUserService.confirmBasket(user.username()));
    }

    @Transactional
    public Optional<BookInstance> addToBasket(String username, String isbn) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(isbn);
        var dbBook = dbBookService.findBookByIsbn(isbn);
        if(dbBook.isEmpty()) {
            return Optional.empty();
        }
        var instanceOptional = dbUserService.addToBasket(username, dbBook.get());
        if (instanceOptional.isEmpty()) {
            dbLendingService.addUserWithBookToQueue(username, dbBook.get());
        }
        return instanceOptional.map(BookInstanceConverter::convert);
    }

    @Transactional
    public Optional<BookInstance> removeFromBasket(User user, BookInstance bookInstance) {
        Objects.requireNonNull(bookInstance);
        Objects.requireNonNull(user);
        return dbUserService.removeFromBasket(user.username(), bookInstance.id()).map(BookInstanceConverter::convert);
    }
}

