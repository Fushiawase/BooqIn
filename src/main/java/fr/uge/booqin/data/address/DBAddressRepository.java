package fr.uge.booqin.data.address;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DBAddressRepository extends CrudRepository<DBAddress, Long> {
}
