package fr.uge.booqin.data.basket;

import fr.uge.booqin.data.user.DBUser;
import fr.uge.booqin.data.validated.DBValidatedBasket;
import fr.uge.booqin.data.validated.DBValidatedBasketItem;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

@Service
public class DBBasketService {
    private final DBBasketServiceWithFailure dbBasketServiceWithFailure;

    public DBBasketService(DBBasketServiceWithFailure dbBasketServiceWithFailure) {
        this.dbBasketServiceWithFailure = Objects.requireNonNull(dbBasketServiceWithFailure);
    }

    @Transactional
    public void addToBasketHistory(DBUser dbUser, DBBasket dbBasket) {
        Objects.requireNonNull(dbUser);
        Objects.requireNonNull(dbBasket);
        var dbValidatedBasket = new DBValidatedBasket();
        dbValidatedBasket.setUsername(dbBasket.getOwner().getUsername());
        dbBasket.getContent().forEach(dbBookInstance -> {
            var dbValidatedBasketItem = new DBValidatedBasketItem();
            dbValidatedBasketItem.setDbBook(dbBookInstance.getBook());
            dbValidatedBasketItem.setLender(dbBookInstance.getOwner());
            dbValidatedBasket.addItem(dbValidatedBasketItem);
        });
        dbBasketServiceWithFailure.save(dbValidatedBasket);
        dbUser.addToPreviousBaskets(dbValidatedBasket);
    }

    public void save(DBValidatedBasket dbValidatedBasket) {
        Objects.requireNonNull(dbValidatedBasket);
        dbBasketServiceWithFailure.save(dbValidatedBasket);
    }

    public Optional<DBBasket> getBasketOfUser(String username){
        return dbBasketServiceWithFailure.getBasketOfUser(username);
    }
}
