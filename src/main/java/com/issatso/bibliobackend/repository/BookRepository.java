package com.issatso.bibliobackend.repository;

import com.issatso.bibliobackend.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Trouver un livre par ISBN
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Trouver des livres par titre (contient, insensible à la casse)
     */
    List<Book> findByTitleContainingIgnoreCase(String title);

    /**
     * Trouver des livres par auteur (contient, insensible à la casse)
     */
    List<Book> findByAuthorContainingIgnoreCase(String author);

    /**
     * Trouver des livres par catégorie
     */
    List<Book> findByCategory(String category);

    /**
     * Recherche multicritères avec pagination
     * Si un paramètre est null, il n'est pas pris en compte dans la recherche
     */
    @Query("SELECT b FROM Book b WHERE " +
            "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
            "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
            "(:category IS NULL OR b.category = :category)")
    Page<Book> searchBooks(
            @Param("title") String title,
            @Param("author") String author,
            @Param("category") String category,
            Pageable pageable
    );

    /**
     * Vérifier si un ISBN existe déjà
     */
    boolean existsByIsbn(String isbn);
}