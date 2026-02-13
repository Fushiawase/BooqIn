package fr.uge.booqin.data.validated;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.user.DBUser;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class DBValidatedBasketItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private DBValidatedBasket validatedBasket;

    @ManyToOne(fetch = FetchType.LAZY)
    private DBBook dbBook;

    @Column(nullable = false)
    private DBUser lender;

    public DBValidatedBasketItem() {
    }

    public DBValidatedBasketItem(DBBook dbBook, DBUser lender) {
        Objects.requireNonNull(dbBook);
        Objects.requireNonNull(lender);

        this.dbBook = dbBook;
        this.lender = lender;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        Objects.requireNonNull(id);
        this.id = id;
    }

    public DBValidatedBasket getValidatedBasket() {
        return validatedBasket;
    }

    public void setValidatedBasket(DBValidatedBasket validatedBasket) {
        Objects.requireNonNull(validatedBasket);
        this.validatedBasket = validatedBasket;
    }

    public DBBook getDbBook() {
        return dbBook;
    }

    public void setDbBook(DBBook dbBook) {
        Objects.requireNonNull(dbBook);
        this.dbBook = dbBook;
    }

    public DBUser getLender() {
        return lender;
    }

    public void setLender(DBUser lender) {
        Objects.requireNonNull(lender);
        this.lender = lender;
    }
}
