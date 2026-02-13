package fr.uge.booqin.data.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DBBookRepository extends CrudRepository<DBBook, String> {

    Optional<DBBook> findBookByIsbn(String isbn);

    List<DBBook> findByNameContainingIgnoreCase(String name);

    @Query("SELECT DISTINCT b FROM DBBook b " +
            "LEFT JOIN b.authors a " +
            "WHERE (:title IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:author IS NULL OR LOWER(a.fullName) LIKE LOWER(CONCAT('%', :author, '%'))) " +
            "AND (:dateMin IS NULL OR b.releaseDate >= :dateMin) " +
            "AND (:dateMax IS NULL OR b.releaseDate <= :dateMax)")
    Page<DBBook> searchBooks(@Param("title") String title,
                             @Param("author") String author,
                             @Param("dateMin") LocalDate dateMin,
                             @Param("dateMax") LocalDate dateMax,
                             Pageable pageable);
}
