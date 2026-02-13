package fr.uge.booqin.data.user;

import fr.uge.booqin.data.basket.DBBasket;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DBUserRepository extends CrudRepository<DBUser, String> {
    Optional<DBUser> findByUsername(String username);

    @Query("SELECT u FROM DBUser u LEFT JOIN FETCH u.favoriteGenres WHERE u.username = :username")
    Optional<DBUser> findByUsernameWithGenres(String username);

    @Query("SELECT u FROM DBUser u LEFT JOIN FETCH u.address WHERE u.username = :username")
    Optional<DBUser> findByUsernameWithAddress(String username);
}