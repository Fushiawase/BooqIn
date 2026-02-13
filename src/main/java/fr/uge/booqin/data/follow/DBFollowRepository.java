package fr.uge.booqin.data.follow;

import fr.uge.booqin.data.book.DBBook;
import fr.uge.booqin.data.collection.DBCollection;
import fr.uge.booqin.data.user.DBUser;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DBFollowRepository extends CrudRepository<DBFollow, Long> {

    Optional<DBFollow> findByFollowerAndFollowedUser(DBUser follower, DBUser followedUser);

    Optional<DBFollow> findByFollowerAndFollowedBook(DBUser follower, DBBook followedBook);

    Optional<DBFollow> findByFollowerAndFollowedCollection(DBUser follower, DBCollection followedCollection);
}
