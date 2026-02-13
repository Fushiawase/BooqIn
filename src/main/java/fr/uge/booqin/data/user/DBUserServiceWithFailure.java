package fr.uge.booqin.data.user;

import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.bookinstance.DBBookInstanceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

@Service
public class DBUserServiceWithFailure {
    private final DBUserRepository dbUserRepository;
    private final DBBookInstanceService dbBookInstanceService;

    public DBUserServiceWithFailure(DBUserRepository dbUserRepository, DBBookInstanceService dbBookInstanceService) {
        this.dbUserRepository = Objects.requireNonNull(dbUserRepository);
        this.dbBookInstanceService = Objects.requireNonNull(dbBookInstanceService);
    }

    public Optional<DBUser> getUserByName(String username) {
        return dbUserRepository.findByUsername(Objects.requireNonNull(username));
    }

    public Optional<DBUser> getUserByNameWithAddress(String username) {
        return dbUserRepository.findByUsernameWithAddress(Objects.requireNonNull(username));
    }

    @Transactional
    public Optional<DBUser> register(DBUser user) {
        Objects.requireNonNull(user);
        if(dbUserRepository.existsById(user.getUsername())) {
            return Optional.empty();
        }
        return Optional.of(dbUserRepository.save(user));
    }

    public Optional<DBUser> getUserByNameWithGenres(String username) {
        Objects.requireNonNull(username);
        return dbUserRepository.findByUsernameWithGenres(username);
    }

    public Optional<String> initOrGetStripeAccountId(String username, Supplier<String> accountCreator) {
        Optional<DBUser> optUser = dbUserRepository.findByUsername(Objects.requireNonNull(username));
        if (optUser.isEmpty()) {
            return Optional.empty();
        }
        var user = optUser.orElseThrow();

        if (user.getStripeAccountId() == null || user.getStripeAccountId().isEmpty()) {
            user.setStripeAccountId(accountCreator.get());
            dbUserRepository.save(user);
        }
        return Optional.of(user.getStripeAccountId());
    }

    public Optional<DBUser> findByUsername(String username){
        return dbUserRepository.findByUsername(username);
    }

    @Transactional
    public Optional<DBBookInstance> removeFromBasket(String username, long id) {
        Objects.requireNonNull(username);
        var maybeBookInstance = dbBookInstanceService.findById(id);
        var maybeUser = getUserByName(username);

        maybeBookInstance.ifPresent(book -> maybeUser.ifPresent(user -> user.getCurrentBasket().removeDBBookInstance(book)));
        return maybeBookInstance;
    }
}
