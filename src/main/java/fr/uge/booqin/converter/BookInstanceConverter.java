package fr.uge.booqin.converter;

import fr.uge.booqin.component.BookInstance;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import org.hibernate.Hibernate;

import java.util.Objects;

public final class BookInstanceConverter {
    public static BookInstance convert(DBBookInstance db) {
        Objects.requireNonNull(db);
        System.out.println(Hibernate.isInitialized(db.getBook()));
        return new BookInstance(db.getId(),
                BookConverter.toDTO(db.getBook()),
                Hibernate.isInitialized(db.getOwner()) ? UserConverter.convert(db.getOwner()) : null,
                Hibernate.isInitialized(db.getBorrower()) ? (db.getBorrower() == null ? null : UserConverter.convert(db.getBorrower())) : null,
                db.getStatus(),
                db.getCreationDate(),
                db.getLastUpdated(),
                db.getCondition());
    }

    public static DBBookInstance convert(BookInstance bi) {
        Objects.requireNonNull(bi);
        return new DBBookInstance(BookConverter.convert(bi.book()), UserConverter.convert(bi.owner()), bi.borrower() == null ? null : UserConverter.convert(bi.borrower()), bi.status(), bi.creationDate(), bi.lastUpdated(), bi.condition());
    }
}
