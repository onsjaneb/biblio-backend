package com.issatso.bibliobackend.repository;

import com.issatso.bibliobackend.entity.BookCopy;
import com.issatso.bibliobackend.entity.Loan;
import com.issatso.bibliobackend.entity.User;
import com.issatso.bibliobackend.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

import java.util.Optional;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {

    /**
     * Compter les prêts actifs d'un membre (ACTIVE ou OVERDUE)
     * Utilisé pour vérifier la limite de 5 livres
     */
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.member.id = :userId AND l.status IN ('ACTIVE', 'OVERDUE')")
    long countActiveLoansByUserId(@Param("userId") Long userId);

    /**
     * Trouver les prêts d'un membre avec des statuts spécifiques
     */
    List<Loan> findByMemberAndStatusIn(User member, List<LoanStatus> statuses);

    /**
     * Trouver tous les prêts d'un membre (historique complet)
     * Triés par date de prêt décroissante (plus récent en premier)
     */
    List<Loan> findByMemberOrderByLoanDateDesc(User member);

    /**
     * Trouver les prêts en retard (pour le scheduler)
     * Un prêt est en retard si la date d'échéance est dépassée et le statut est ACTIVE
     */
    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' AND l.dueDate < :today")
    List<Loan> findOverdueLoans(@Param("today") LocalDate today);

    /**
     * Trouver tous les prêts par statut
     */
    List<Loan> findByStatus(LoanStatus status);

    /**
     * Trouver tous les prêts actifs ou en retard
     */
    @Query("SELECT l FROM Loan l WHERE l.status IN ('ACTIVE', 'OVERDUE') ORDER BY l.loanDate DESC")
    List<Loan> findAllActiveLoans();

    /**
     * Trouver les prêts d'un exemplaire spécifique
     */
    List<Loan> findByBookCopyOrderByLoanDateDesc(BookCopy bookCopy);

    /**
     * Trouver le prêt actif d'un exemplaire
     */
    @Query("SELECT l FROM Loan l WHERE l.bookCopy.id = :copyId AND l.status IN ('ACTIVE', 'OVERDUE')")
    Optional<Loan> findActiveLoanByCopyId(@Param("copyId") Long copyId);

    /**
     * Trouver les prêts retournés entre deux dates
     */
    @Query("SELECT l FROM Loan l WHERE l.returnDate BETWEEN :startDate AND :endDate")
    List<Loan> findLoansReturnedBetween(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    /**
     * Statistiques : Nombre de prêts par statut
     */
    long countByStatus(LoanStatus status);
}