package fr.uge.booqin.data.collection;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DBInstanceCollectionRepository extends CrudRepository<DBInstanceCollection, Long> {
}
