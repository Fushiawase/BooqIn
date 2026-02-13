package fr.uge.booqin.converter;

import fr.uge.booqin.component.ValidatedBasket;
import fr.uge.booqin.component.ValidatedBasketItem;
import fr.uge.booqin.data.validated.DBValidatedBasket;
import fr.uge.booqin.data.validated.DBValidatedBasketItem;
import java.util.Objects;

public final class ValidatedBasketConverter {

    public static DBValidatedBasket convert(ValidatedBasket vb) {
        Objects.requireNonNull(vb);

        var dbValidatedBasket = new DBValidatedBasket(vb.username());
        dbValidatedBasket.setValidatedDate(vb.validatedDate());

        vb.items().forEach(item -> {
            var dbItem = new DBValidatedBasketItem(
                BookConverter.convert(item.book()),
                UserConverter.convert(item.lender())
            );
            dbValidatedBasket.addItem(dbItem);
        });

        return dbValidatedBasket;
    }

    public static ValidatedBasket convert(DBValidatedBasket db) {
        Objects.requireNonNull(db);

        var items = db.getItems().stream()
            .map(dbItem -> new ValidatedBasketItem(
                BookConverter.toDTO(dbItem.getDbBook()),
                UserConverter.convert(dbItem.getLender())
            ))
            .toList();

        return new ValidatedBasket(
            db.getUsername(),
            db.getValidatedDate(),
            items
        );
    }
}
