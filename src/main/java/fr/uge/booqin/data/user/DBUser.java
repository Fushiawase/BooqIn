package fr.uge.booqin.data.user;

import fr.uge.booqin.data.address.DBAddress;
import fr.uge.booqin.data.basket.DBBasket;
import fr.uge.booqin.data.bookinstance.DBBookInstance;
import fr.uge.booqin.data.collection.DBInstanceCollection;
import fr.uge.booqin.data.genre.DBGenre;
import fr.uge.booqin.data.validated.DBValidatedBasket;
import jakarta.persistence.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Entity
public class DBUser implements UserDetails {

    @Version
    Long version;
    @Id
    @Column(name = "user_name")
    private String username;
    @Column(name = "first_name")
    private String firstname;
    @Column(name = "last_name")
    private String lastname;
    @Column(nullable = false)
    private String email;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    //@ManyToOne(optional = false, fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    //@ManyToOne(optional = false, fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    private DBAddress address;

    @Column(nullable = false)
    private String password;

    @ManyToMany
    private Set<DBGenre> favoriteGenres = new HashSet<>();
    @Column(name = "stripe_account_id")
    private String stripeAccountId;
    @OneToOne(cascade = CascadeType.ALL)
    private DBBasket currentBasket = new DBBasket(this);
    @OneToMany
    private List<DBValidatedBasket> previousBaskets = new ArrayList<>();
    @OneToOne
    private DBInstanceCollection borrowed;
    @OneToOne
    private DBInstanceCollection lended;

    public DBUser() {
    }

    public DBUser(String username, String firstname, String lastname, String email, DBAddress address, String password, String stripeAccountId) {
        this.username = Objects.requireNonNull(username);
        this.firstname = Objects.requireNonNull(firstname);
        this.lastname = Objects.requireNonNull(lastname);
        this.email = Objects.requireNonNull(email);
        this.address = Objects.requireNonNull(address);
        this.password = Objects.requireNonNull(password);
        this.stripeAccountId = Objects.requireNonNull(stripeAccountId);
    }

    public DBUser(String username, String firstname, String lastname, String email, DBAddress address) {
        this.username = Objects.requireNonNull(username);
        this.firstname = Objects.requireNonNull(firstname);
        this.lastname = Objects.requireNonNull(lastname);
        this.email = Objects.requireNonNull(email);
        this.address = Objects.requireNonNull(address);
    }

    public DBInstanceCollection getBorrowed() {
        return borrowed;
    }

    public void setBorrowed(DBInstanceCollection borrowed) {
        this.borrowed = Objects.requireNonNull(borrowed);
    }

    public DBInstanceCollection getLended() {
        return lended;
    }

    public void setLended(DBInstanceCollection lended) {
        this.lended = Objects.requireNonNull(lended);
    }

    public List<DBValidatedBasket> getPreviousBaskets() {
        return previousBaskets;
    }

    public void setPreviousBaskets(List<DBValidatedBasket> previousBaskets) {
        this.previousBaskets = Objects.requireNonNull(previousBaskets);
    }

    public void addToPreviousBaskets(DBValidatedBasket dbValidatedBasket) {
        this.previousBaskets.add(Objects.requireNonNull(dbValidatedBasket));
    }

    public DBBasket getCurrentBasket() {
        return currentBasket;
    }

    public void setCurrentBasket(DBBasket currentBasket) {
        this.currentBasket = Objects.requireNonNull(currentBasket);
    }

    public Set<DBGenre> getFavoriteGenres() {
        return favoriteGenres;
    }

    public void setFavoriteGenres(Set<DBGenre> favoriteGenres) {
        this.favoriteGenres = Objects.requireNonNull(favoriteGenres);
    }

    @Override
    public String toString() {
        return "DBUser{" + "username='" + username + '\'' + ", firstname='" + firstname + '\'' + ", lastname='" + lastname + '\'' + ", email='" + email + '\'' + ", address=" + address + ", favoriteGenres=" + favoriteGenres + ", stripeAccId=" + stripeAccountId + ", version=" + version + '}';
    }

    public String getFirstName() {
        return firstname;
    }

    public void setFirstName(String firstName) {
        this.firstname = Objects.requireNonNull(firstName);
    }

    public String getLastName() {
        return lastname;
    }

    public void setLastName(String lastName) {
        this.lastname = Objects.requireNonNull(lastName);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = Objects.requireNonNull(email);
    }

    @Override
    public String getUsername() {
        return username;
    }

    public void setUserName(String username) {
        this.username = Objects.requireNonNull(username);
    }

    public DBAddress getAddress() {
        return address;
    }

    public void setAddress(DBAddress address) {
        this.address = Objects.requireNonNull(address);
    }

    //TODO : Sera utilisée lors de la gestion des roles user / admin
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Objects.requireNonNull(password);
    }

    public String getStripeAccountId() {
        return stripeAccountId;
    }

    public void setStripeAccountId(String stripeAccountId) {
        this.stripeAccountId = stripeAccountId;
    }

}


