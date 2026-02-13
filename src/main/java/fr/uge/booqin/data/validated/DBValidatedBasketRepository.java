package fr.uge.booqin.data.validated;

import fr.uge.booqin.data.validated.DBValidatedBasket;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DBValidatedBasketRepository extends CrudRepository<DBValidatedBasket,Long> {
}
