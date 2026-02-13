package fr.uge.booqin.data.address;

import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class DBAddressServiceWithFailure {
    private final DBAddressRepository dbAddressRepository;

    public DBAddressServiceWithFailure(DBAddressRepository dbAddressRepository) {
        this.dbAddressRepository = Objects.requireNonNull(dbAddressRepository);
    }

    public void save(DBAddress address) {
        dbAddressRepository.save(Objects.requireNonNull(address));
    }
}
