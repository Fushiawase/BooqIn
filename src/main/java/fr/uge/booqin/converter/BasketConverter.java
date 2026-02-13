package fr.uge.booqin.converter;

import fr.uge.booqin.component.Basket;
import fr.uge.booqin.data.basket.DBBasket;
import org.hibernate.Hibernate;

import java.util.Objects;
import java.util.stream.Collectors;

public final class BasketConverter {
    public static Basket convert(DBBasket dbBasket) {
        Objects.requireNonNull(dbBasket);
        return new Basket(dbBasket.getContent().stream().map(BookInstanceConverter::convert).collect(Collectors.toUnmodifiableSet()), Hibernate.isInitialized(dbBasket.getOwner()) ? UserConverter.convert(dbBasket.getOwner()) : null);
    }

    public static DBBasket convert(Basket basket) {
        Objects.requireNonNull(basket);
        return new DBBasket(basket.content().stream().map(BookInstanceConverter::convert).collect(Collectors.toUnmodifiableSet()), UserConverter.convert(basket.owner()));
    }
}
