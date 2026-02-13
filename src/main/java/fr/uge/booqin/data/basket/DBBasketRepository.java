package fr.uge.booqin.data.basket;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DBBasketRepository extends CrudRepository<DBBasket, Long> {
    @EntityGraph(attributePaths = {"content", "content.book", "content.owner"})
    @Query("SELECT b FROM DBBasket b WHERE b.owner.username = :username")
    Optional<DBBasket> getBasketOfUser(String username);
}
