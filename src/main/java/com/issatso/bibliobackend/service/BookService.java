package com.issatso.bibliobackend.service;

import com.issatso.bibliobackend.dto.BookCopyDTO;
import com.issatso.bibliobackend.dto.BookDTO;
import com.issatso.bibliobackend.entity.Book;
import com.issatso.bibliobackend.entity.BookCopy;
import com.issatso.bibliobackend.enums.CopyStatus;
import com.issatso.bibliobackend.exception.ResourceNotFoundException;
import com.issatso.bibliobackend.exception.UserAlreadyExistsException;
import com.issatso.bibliobackend.repository.BookCopyRepository;
import com.issatso.bibliobackend.repository.BookRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    /**
     * Recherche multicritères avec pagination
     */
    public Page<BookDTO> searchBooks(String title, String author, String category, Pageable pageable) {
        Page<Book> books = bookRepository.searchBooks(title, author, category, pageable);
        return books.map(this::mapToDTO);
    }

    /**
     * Récupérer tous les livres
     */
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer un livre par ID
     */
    public BookDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + id));
        return mapToDTO(book);
    }

    /**
     * Récupérer un livre par ISBN
     */
    public BookDTO getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ISBN : " + isbn));
        return mapToDTO(book);
    }


    /**
     * Créer un nouveau livre
     */
    public BookDTO createBook(BookDTO bookDTO) {
        // Vérifier si l'ISBN existe déjà
        if (bookRepository.existsByIsbn(bookDTO.getIsbn())) {
            throw new UserAlreadyExistsException("Un livre avec cet ISBN existe déjà : " + bookDTO.getIsbn());
        }

        Book book = new Book();
        book.setIsbn(bookDTO.getIsbn());
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setPublisher(bookDTO.getPublisher());
        book.setCategory(bookDTO.getCategory());
        book.setDescription(bookDTO.getDescription());

        Book savedBook = bookRepository.save(book);
        return mapToDTO(savedBook);
    }

    /**
     * Mettre à jour un livre
     */
    public BookDTO updateBook(BookDTO bookDTO) {
        Book book = bookRepository.findById(bookDTO.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + bookDTO.getId()));

        // L'ISBN ne peut pas être modifié
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setPublisher(bookDTO.getPublisher());
        book.setCategory(bookDTO.getCategory());
        book.setDescription(bookDTO.getDescription());

        Book updatedBook = bookRepository.save(book);
        return mapToDTO(updatedBook);
    }

    /**
     * Supprimer un livre
     */
    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + id));

        // Vérifier qu'aucun exemplaire n'est actuellement emprunté
        long borrowedCopies = book.getCopies().stream()
                .filter(copy -> copy.getStatus() == CopyStatus.BORROWED)
                .count();

        if (borrowedCopies > 0) {
            throw new IllegalStateException("Impossible de supprimer ce livre car " + borrowedCopies + " exemplaire(s) sont actuellement empruntés.");
        }

        bookRepository.delete(book);
    }



    /**
     * Ajouter un exemplaire (BookCopy) à un livre
     */
    public void addCopy(Long bookId, String barcode) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + bookId));

        // Vérifier que le code-barres n'existe pas déjà
        if (bookCopyRepository.existsByBarcode(barcode)) {
            throw new UserAlreadyExistsException("Un exemplaire avec ce code-barres existe déjà : " + barcode);
        }

        BookCopy copy = new BookCopy();
        copy.setBarcode(barcode);
        copy.setBook(book);
        copy.setStatus(CopyStatus.AVAILABLE);

        bookCopyRepository.save(copy);
    }

    /**
     * Récupérer la disponibilité d'un livre
     */
    public Map<String, Object> getAvailability(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + bookId));

        long totalCopies = bookCopyRepository.countByBookId(bookId);
        long availableCopies = bookCopyRepository.countAvailableCopiesByBookId(bookId);

        Map<String, Object> availability = new HashMap<>();
        availability.put("bookTitle", book.getTitle());
        availability.put("totalCopies", totalCopies);
        availability.put("availableCopies", availableCopies);
        availability.put("isAvailable", availableCopies > 0);

        return availability;
    }

    /**
     * Récupérer tous les exemplaires d'un livre
     */
    public List<BookCopyDTO> getCopiesByBookId(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Livre non trouvé avec l'ID : " + bookId));

        return book.getCopies().stream()
                .map(this::mapCopyToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les exemplaires disponibles d'un livre
     */
    public List<BookCopyDTO> getAvailableCopiesByBookId(Long bookId) {
        List<BookCopy> copies = bookCopyRepository.findAvailableCopiesByBookId(bookId);
        return copies.stream()
                .map(this::mapCopyToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les livres récents (pour la page d'accueil)
     */
    public List<BookDTO> getRecentBooks(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "id"));
        return bookRepository.findAll(pageable)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Récupérer les livres avec au moins un exemplaire disponible
     */
    public List<BookDTO> getBooksWithAvailableCopies() {
        return bookRepository.findAll().stream()
                .filter(book -> bookCopyRepository.countAvailableCopiesByBookId(book.getId()) > 0)
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Statistiques : Nombre total de livres
     */
    public long getTotalBooks() {
        return bookRepository.count();
    }

    /**
     * Statistiques : Nombre total d'exemplaires disponibles
     */
    public long getTotalAvailableCopies() {
        return bookCopyRepository.findByStatus(CopyStatus.AVAILABLE).size();
    }

    public List<BookDTO> getLowStockBooks() {
        return bookRepository.findAll().stream()
                .filter(book -> {
                    long available = bookCopyRepository.countAvailableCopiesByBookId(book.getId());
                    long total = bookCopyRepository.countByBookId(book.getId());
                    return available < (total * 0.3); // Moins de 30% disponibles
                })
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Mapper Book → BookDTO
     */
    private BookDTO mapToDTO(Book book) {
        BookDTO dto = new BookDTO();
        dto.setId(book.getId());
        dto.setIsbn(book.getIsbn());
        dto.setTitle(book.getTitle());
        dto.setAuthor(book.getAuthor());
        dto.setPublisher(book.getPublisher());
        dto.setCategory(book.getCategory());
        dto.setDescription(book.getDescription());

        // Calculer les statistiques
        dto.setTotalCopies((int) bookCopyRepository.countByBookId(book.getId()));
        dto.setAvailableCopies((int) bookCopyRepository.countAvailableCopiesByBookId(book.getId()));

        return dto;
    }

    /**
     * Mapper BookCopy → BookCopyDTO
     */
    private BookCopyDTO mapCopyToDTO(BookCopy copy) {
        BookCopyDTO dto = new BookCopyDTO();
        dto.setId(copy.getId());
        dto.setBarcode(copy.getBarcode());
        dto.setStatus(copy.getStatus());
        dto.setBookId(copy.getBook().getId());
        dto.setBookTitle(copy.getBook().getTitle());
        dto.setBookIsbn(copy.getBook().getIsbn());
        return dto;
    }

}