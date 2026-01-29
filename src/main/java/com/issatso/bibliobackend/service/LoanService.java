package com.issatso.bibliobackend.service;

import com.issatso.bibliobackend.dto.LoanRequestDTO;
import com.issatso.bibliobackend.dto.LoanResponseDTO;
import com.issatso.bibliobackend.entity.BookCopy;
import com.issatso.bibliobackend.entity.Loan;
import com.issatso.bibliobackend.entity.User;
import com.issatso.bibliobackend.enums.CopyStatus;
import com.issatso.bibliobackend.enums.LoanStatus;
import com.issatso.bibliobackend.exception.BookNotAvailableException;
import com.issatso.bibliobackend.exception.LoanLimitExceededException;
import com.issatso.bibliobackend.exception.MemberSuspendedException;
import com.issatso.bibliobackend.exception.ResourceNotFoundException;
import com.issatso.bibliobackend.repository.BookCopyRepository;
import com.issatso.bibliobackend.repository.LoanRepository;
import com.issatso.bibliobackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private UserRepository userRepository;

    private static final int MAX_LOANS = 5;
    private static final int LOAN_DURATION_DAYS = 21;
    private static final int EXTENSION_DAYS = 14;

    /**
     * LOGIQUE MÉTIER CRITIQUE : Enregistrer un emprunt (checkout)
     *
     * Validations :
     * 1. L'exemplaire existe et est disponible
     * 2. Le membre existe et n'est pas suspendu
     * 3. Le membre n'a pas déjà 5 livres empruntés
     */

    public LoanResponseDTO checkoutBook(LoanRequestDTO request) {

        // 1. Récupérer l'exemplaire
        BookCopy copy = bookCopyRepository.findById(request.getBookCopyId())
                .orElseThrow(() -> new ResourceNotFoundException("Exemplaire non trouvé avec l'ID : " + request.getBookCopyId()));

        // 2. Récupérer le membre
        User member = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + request.getUserId()));

        // === VALIDATIONS COMPLEXES ===

        // 3.1. Vérifier que l'exemplaire n'est pas déjà prêté
        if (copy.getStatus() != CopyStatus.AVAILABLE) {
            throw new BookNotAvailableException(
                    "Cet exemplaire n'est pas disponible. Statut actuel : " + copy.getStatus()
            );
        }

        // 3.2. Vérifier que le membre n'a pas plus de 5 livres empruntés
        long activeLoans = loanRepository.countActiveLoansByUserId(member.getId());
        if (activeLoans >= MAX_LOANS) {
            throw new LoanLimitExceededException(
                    "Vous avez déjà " + MAX_LOANS + " livres empruntés. Veuillez en retourner avant d'emprunter à nouveau."
            );
        }

        // 3.3. Vérifier que le membre n'est pas suspendu
        if (member.isSuspended()) {
            throw new MemberSuspendedException(
                    "Votre compte est suspendu. Raison : " + member.getSuspensionReason()
            );
        }

        // === CRÉATION DU PRÊT ===

        // 4. Calculer la date d'échéance : Date du jour + 21 jours
        LocalDate today = LocalDate.now();
        LocalDate dueDate = today.plusDays(LOAN_DURATION_DAYS);

        // 5. Créer le prêt
        Loan loan = new Loan();
        loan.setBookCopy(copy);
        loan.setMember(member);
        loan.setLoanDate(today);
        loan.setDueDate(dueDate);
        loan.setStatus(LoanStatus.ACTIVE);

        // 6. Mettre à jour le statut de l'exemplaire
        copy.setStatus(CopyStatus.BORROWED);
        bookCopyRepository.save(copy);

        // 7. Sauvegarder le prêt
        Loan savedLoan = loanRepository.save(loan);

        // 8. Retourner le DTO
        return mapToDTO(savedLoan);
    }

    /**
     * Retourner un livre
     */
    public LoanResponseDTO returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Prêt non trouvé avec l'ID : " + loanId));

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException("Ce livre a déjà été retourné le " + loan.getReturnDate());
        }

        // Marquer comme retourné
        loan.setReturnDate(LocalDate.now());
        loan.setStatus(LoanStatus.RETURNED);

        // Libérer l'exemplaire
        BookCopy copy = loan.getBookCopy();
        copy.setStatus(CopyStatus.AVAILABLE);
        bookCopyRepository.save(copy);

        // Si le membre était suspendu à cause de ce prêt, le réactiver
        User member = loan.getMember();
        if (member.isSuspended()) {
            // Vérifier s'il n'a plus d'autres prêts en retard
            long overdueLoans = loanRepository.findByMemberAndStatusIn(
                    member,
                    Arrays.asList(LoanStatus.OVERDUE)
            ).size();

            if (overdueLoans == 0) {
                member.setSuspended(false);
                member.setSuspensionReason(null);
                userRepository.save(member);
            }
        }

        Loan savedLoan = loanRepository.save(loan);
        return mapToDTO(savedLoan);
    }

    /**
     * Prolonger un prêt (+14 jours)
     */
    public LoanResponseDTO extendLoan(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Prêt non trouvé avec l'ID : " + loanId));

        // Vérifier qu'il n'est pas déjà retourné
        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalStateException("Impossible de prolonger un prêt déjà retourné.");
        }

        // Vérifier qu'il n'est pas en retard
        if (loan.getStatus() == LoanStatus.OVERDUE) {
            throw new IllegalStateException("Impossible de prolonger un prêt en retard. Veuillez d'abord retourner le livre.");
        }

        // Prolonger de 14 jours
        loan.setDueDate(loan.getDueDate().plusDays(EXTENSION_DAYS));
        Loan savedLoan = loanRepository.save(loan);

        return mapToDTO(savedLoan);
    }

    /**
     * Récupérer mes prêts actifs (ACTIVE ou OVERDUE)
     */
    public List<LoanResponseDTO> getMyActiveLoans(String username) {
        User member = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + username));

        List<LoanStatus> activeStatuses = Arrays.asList(LoanStatus.ACTIVE, LoanStatus.OVERDUE);
        List<Loan> loans = loanRepository.findByMemberAndStatusIn(member, activeStatuses);

        return loans.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer tous les prêts actifs (pour bibliothécaire/admin)
     */
    public List<LoanResponseDTO> getAllActiveLoans() {
        List<Loan> loans = loanRepository.findAllActiveLoans();
        return loans.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer l'historique complet des prêts d'un membre
     */
    public List<LoanResponseDTO> getLoanHistory(Long userId) {
        User member = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));

        List<Loan> loans = loanRepository.findByMemberOrderByLoanDateDesc(member);
        return loans.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer un prêt par ID
     */
    public LoanResponseDTO getLoanById(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prêt non trouvé avec l'ID : " + id));
        return mapToDTO(loan);
    }

    /**
     * Statistiques : Nombre de prêts actifs
     */
    public long countActiveLoans() {
        return loanRepository.findAllActiveLoans().size();
    }

    /**
     * Récupérer les prêts en retard (pour le scheduler)
     */
    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDate.now());
    }

    /**
     * Marquer les prêts en retard (appelé par le scheduler)
     */
    public void markOverdueLoans() {
        LocalDate today = LocalDate.now();
        List<Loan> overdueLoans = loanRepository.findOverdueLoans(today);

        for (Loan loan : overdueLoans) {
            loan.setStatus(LoanStatus.OVERDUE);
            loanRepository.save(loan);

            // Suspendre le membre
            User member = loan.getMember();
            if (!member.isSuspended()) {
                member.setSuspended(true);
                member.setSuspensionReason(
                        "Retard de restitution pour : " + loan.getBookCopy().getBook().getTitle() +
                                " (Date limite : " + loan.getDueDate() + ")"
                );
                userRepository.save(member);
            }
        }
    }

    public LoanResponseDTO findActiveLoanByBarcode(String barcode) {
        BookCopy copy = bookCopyRepository.findByBarcode(barcode)
                .orElseThrow(() -> new ResourceNotFoundException("Exemplaire non trouvé avec le code-barres : " + barcode));

        Loan loan = loanRepository.findActiveLoanByCopyId(copy.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Aucun prêt actif trouvé pour cet exemplaire"));

        return mapToDTO(loan);
    }

    public long getActiveLoansCount() {
        return loanRepository.findAllActiveLoans().size();
    }

    public long getOverdueLoansCount() {
        return loanRepository.findOverdueLoans(LocalDate.now()).size();
    }

    public List<LoanResponseDTO> getRecentLoans(int limit) {
        List<Loan> loans = loanRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "loanDate"))
        ).getContent();

        return loans.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public long getOverdueCountByUsername(String username) {
        User member = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + username));

        return loanRepository.findByMemberAndStatusIn(
                member, Arrays.asList(LoanStatus.OVERDUE)
        ).size();
    }

    public List<LoanResponseDTO> getLoanHistoryByUsername(String username) {
        User member = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé : " + username));

        List<Loan> loans = loanRepository.findByMemberOrderByLoanDateDesc(member);
        return loans.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<LoanResponseDTO> getActiveLoansByUsername(String username) {
        return getMyActiveLoans(username);
    }

    /**
     * Mapper Loan → LoanResponseDTO
     */
    private LoanResponseDTO mapToDTO(Loan loan) {
        LoanResponseDTO dto = new LoanResponseDTO();
        dto.setId(loan.getId());
        dto.setBookTitle(loan.getBookCopy().getBook().getTitle());
        dto.setBookIsbn(loan.getBookCopy().getBook().getIsbn());
        dto.setCopyBarcode(loan.getBookCopy().getBarcode());
        dto.setMemberUsername(loan.getMember().getUsername());
        dto.setMemberName(loan.getMember().getFirstName() + " " + loan.getMember().getLastName());
        dto.setLoanDate(loan.getLoanDate());
        dto.setDueDate(loan.getDueDate());
        dto.setReturnDate(loan.getReturnDate());
        dto.setStatus(loan.getStatus());

        // Calculer si le prêt est en retard
        dto.setIsOverdue(
                loan.getReturnDate() == null &&
                        loan.getDueDate().isBefore(LocalDate.now())
        );

        return dto;
    }
}