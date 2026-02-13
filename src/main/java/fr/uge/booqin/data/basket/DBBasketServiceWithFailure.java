package fr.uge.booqin.data.basket;

import fr.uge.booqin.data.validated.DBValidatedBasket;
import fr.uge.booqin.data.validated.DBValidatedBasketRepository;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class DBBasketServiceWithFailure {
    private final DBBasketRepository dbBasketRepository;
    private final DBValidatedBasketRepository dbValidatedBasketRepository;

    public DBBasketServiceWithFailure(DBBasketRepository dbBasketRepository, DBValidatedBasketRepository dbValidatedBasketRepository) {
        this.dbBasketRepository = Objects.requireNonNull(dbBasketRepository);
        this.dbValidatedBasketRepository = Objects.requireNonNull(dbValidatedBasketRepository);
    }

    public void save(DBValidatedBasket dbValidatedBasket) {
        Objects.requireNonNull(dbValidatedBasket);
        dbValidatedBasketRepository.save(dbValidatedBasket);
    }

    public Optional<DBBasket> getBasketOfUser(String username){
        return dbBasketRepository.getBasketOfUser(username);
    }
}
