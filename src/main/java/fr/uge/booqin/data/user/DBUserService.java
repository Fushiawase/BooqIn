package fr.uge.booqin.data.user;

import fr.uge.booqin.application.NotificationService;
import fr.uge.booqin.application.CollectionService;
import fr.uge.booqin.data.address.DBAddress;
import fr.uge.booqin.data.address.DBAddressService;
import fr.uge.booqin.component.Basket;
import fr.uge.booqin.data.basket.DBBasket;
import fr.uge.booqin.data.basket.DBBasketService;
import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.book.DBBookService;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.bookinstance.DBBookInstanceService;
import fr.uge.booqin.data.genre.DBGenre;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

@Service
public class DBUserService {
    private final DBUserServiceWithFailure dbUserServiceWithFailure;
    private final DBBookInstanceService dbBookInstanceService;

    private final DBBasketService dbBasketService;

    private final DBBookService dbBookService;

    private final NotificationService notificationService;

    private final TaskScheduler taskScheduler;

    private final ConcurrentHashMap<Long, ScheduledFuture<?>> schedulesMap = new ConcurrentHashMap<>();

    public DBUserService(DBUserServiceWithFailure dbUserServiceWithFailure, DBBookInstanceService dbBookInstanceService, DBBookService dbBookService, DBBasketService dbBasketService, NotificationService notificationService, TaskScheduler taskScheduler) {
        this.dbUserServiceWithFailure = Objects.requireNonNull(dbUserServiceWithFailure);
        this.dbBookInstanceService = Objects.requireNonNull(dbBookInstanceService);
        this.dbBookService = Objects.requireNonNull(dbBookService);
        this.dbBasketService = Objects.requireNonNull(dbBasketService);
        this.notificationService = notificationService;
        this.taskScheduler = Objects.requireNonNull(taskScheduler);
    }

    public Optional<DBUser> getUserByName(String username) {
        return dbUserServiceWithFailure.getUserByName(Objects.requireNonNull(username));
    }

    public Optional<DBUser> getUserByNameWithAddress(String username) {
        return dbUserServiceWithFailure.getUserByNameWithAddress(Objects.requireNonNull(username));
    }

    public Optional<DBBasket> getBasketOfUser(String username) {
        return dbBasketService.getBasketOfUser(username);
    }

    public Optional<DBUser> register(DBUser user) {
        Objects.requireNonNull(user);
        return dbUserServiceWithFailure.register(user);
    }

    @Transactional
    public Optional<DBGenre> addGenre(DBUser dbUser, DBGenre dbNewGenre) {
        Objects.requireNonNull(dbUser);
        Objects.requireNonNull(dbNewGenre);
        var maybeUser = dbUserServiceWithFailure.getUserByNameWithGenres(dbUser.getUsername());
        if (maybeUser.isEmpty()) {
            return Optional.empty();
        }
        maybeUser.orElseThrow(AssertionError::new).getFavoriteGenres().add(dbNewGenre);
        return Optional.of(dbNewGenre);
    }

    public Set<DBGenre> getSelectedGenres(DBUser user) {
        return dbUserServiceWithFailure.getUserByNameWithGenres(Objects.requireNonNull(user).getUsername()).map(DBUser::getFavoriteGenres).orElseGet(Set::of);
    }

    @Transactional
    public Optional<String> initOrGetStripeAccountId(String username, Supplier<String> accountCreator) {
        return dbUserServiceWithFailure.initOrGetStripeAccountId(username, accountCreator);
    }


    public Optional<DBUser> findByUsername(String username){
        return dbUserServiceWithFailure.findByUsername(username);
    }

    @Transactional
    public DBBasket confirmBasket(String username) {
        Objects.requireNonNull(username);
        var dbUser = getUserByName(username).orElseThrow(IllegalStateException::new);
        var dbBasket = dbUser.getCurrentBasket();
        dbBasket.getContent().forEach(dbi -> {
            schedulesMap.computeIfPresent(dbi.getId(), (key, future) -> {
                future.cancel(true);
                return null; // returning null removes the entry
            });
            dbi.setStatus(DBBookInstance.BookStatus.BEING_SHIPPED);
        });
        dbBasketService.addToBasketHistory(dbUser, dbBasket);
        dbBasket.getContent().clear();
        return dbBasket;
    }

    @Transactional
    public Optional<DBBookInstance> addToBasket(String username, DBBook dbBook) {
        Objects.requireNonNull(username);
        Objects.requireNonNull(dbBook);

        var allAvailableInstances = dbBookInstanceService.findAllByDBBookAndStatus(dbBook, DBBookInstance.BookStatus.IDLE);

        var dbBookInstanceOpt = allAvailableInstances.stream().findAny();
        if (dbBookInstanceOpt.isEmpty()) {
            return Optional.empty();
        }

        var dbBookInstance = dbBookInstanceOpt.get();
        var dbUser = getUserByName(username).orElseThrow(IllegalStateException::new);
        addDBBookInstanceToUser(dbUser, dbBookInstance);
        return dbBookInstanceOpt;
    }

    private void addDBBookInstanceToUser(DBUser dbUser, DBBookInstance dbBookInstance){
        dbUser.getCurrentBasket().addDBBookInstance(dbBookInstance);
        Instant executionTime = Instant.now().plus(30, ChronoUnit.SECONDS);
        ScheduledFuture<?> future = taskScheduler.schedule(() -> {
            notificationService.notifyItemExpired(dbUser.getUsername(), dbBookInstance.getBook().getName());
            dbUserServiceWithFailure.removeFromBasket(dbUser.getUsername(), dbBookInstance.getId()).orElseThrow(() -> new IllegalStateException(":((((("));
        }, executionTime);
        schedulesMap.put(dbBookInstance.getId(), future);
    }

    @Transactional
    public Optional<DBBookInstance> removeFromBasket(String username, long id) {
        Objects.requireNonNull(username);
        return dbUserServiceWithFailure.removeFromBasket(username, id);
    }
}
