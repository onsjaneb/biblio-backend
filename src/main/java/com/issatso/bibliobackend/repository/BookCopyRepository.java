package com.issatso.bibliobackend.repository;

import com.issatso.bibliobackend.entity.Book;
import com.issatso.bibliobackend.entity.BookCopy;
import com.issatso.bibliobackend.enums.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookCopyRepository extends JpaRepository<BookCopy, Long> {

    /**
     * Trouver un exemplaire par code-barres
     */
    Optional<BookCopy> findByBarcode(String barcode);

    /**
     * Trouver tous les exemplaires d'un livre
     */
    List<BookCopy> findByBook(Book book);

    /**
     * Trouver tous les exemplaires d'un livre avec un statut spécifique
     */
    List<BookCopy> findByBookAndStatus(Book book, CopyStatus status);

    /**
     * Trouver tous les exemplaires par statut
     */
    List<BookCopy> findByStatus(CopyStatus status);

    /**
     * Compter les exemplaires disponibles pour un livre donné
     */
    @Query("SELECT COUNT(bc) FROM BookCopy bc WHERE bc.book.id = :bookId AND bc.status = 'AVAILABLE'")
    long countAvailableCopiesByBookId(@Param("bookId") Long bookId);

    /**
     * Compter le total d'exemplaires pour un livre donné
     */
    long countByBookId(Long bookId);

    /**
     * Compter les exemplaires par livre et statut
     */
    long countByBookAndStatus(Book book, CopyStatus status);

    /**
     * Vérifier si un code-barres existe déjà
     */
    boolean existsByBarcode(String barcode);

    /**
     * Trouver les exemplaires disponibles d'un livre spécifique
     */
    @Query("SELECT bc FROM BookCopy bc WHERE bc.book.id = :bookId AND bc.status = 'AVAILABLE'")
    List<BookCopy> findAvailableCopiesByBookId(@Param("bookId") Long bookId);
}