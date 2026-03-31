package inet.bibliotheque.adapter.outbound.persistence.jpa.repository;

import inet.bibliotheque.adapter.exception.BookNotFoundException;
import inet.bibliotheque.adapter.exception.CopyNotFoundException;
import inet.bibliotheque.adapter.outbound.persistence.jpa.entity.BookJpa;
import inet.bibliotheque.adapter.outbound.persistence.jpa.repository.mapper.BookJpaMapper;
import inet.bibliotheque.domain.book.Book;
import inet.bibliotheque.domain.book.BookId;
import inet.bibliotheque.domain.book.BookRepository;
import inet.bibliotheque.domain.book.CopyId;
import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import java.util.List;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;

public class JpaBookRepository implements BookRepository {

    private final BookSpringRepository bookSpringRepository;
    private final BookJpaMapper bookJpaMapper;

    public JpaBookRepository(BookSpringRepository bookSpringRepository, BookJpaMapper bookJpaMapper) {
        this.bookSpringRepository = bookSpringRepository;
        this.bookJpaMapper = bookJpaMapper;
    }

    @Override
    public void insert(Book value) {
        bookSpringRepository.save(bookJpaMapper.fromDomain(value));
    }

    @Override
    public void update(Book value) {
        BookJpa bookJpa = bookSpringRepository
                .findByIdWithCopies(value.getId().value())
                .orElseThrow(() -> new BookNotFoundException(value.getId().value()));
        bookJpaMapper.fromDomain(bookJpa, value);
        bookSpringRepository.save(bookJpa);
    }

    @Override
    public void deleteOrphanCopies(BookId bookId, List<CopyId> orphanCopyIds) {
        List<UUID> orphanUuids = orphanCopyIds.stream()
                .map(CopyId::value)
                .toList();
        if (!orphanUuids.isEmpty()) {
            bookSpringRepository.deleteOrphanCopies(bookId.value(), orphanUuids);
        }
    }

    @Override
    public Book findById(BookId bookId) {
        return bookSpringRepository
                .findByIdWithCopies(bookId.value())
                .map(bookJpaMapper::toDomain)
                .orElseThrow(() -> new BookNotFoundException(bookId.value()));
    }

    @Override
    public Book findById(BookId bookId, CopyId copyId) {
        Book book = findById(bookId);
        if (!book.hasCopy(copyId)) {
            throw new CopyNotFoundException(copyId.value());
        }
        return book;
    }

    @Override
    public void deleteById(BookId bookId) {
        try {
            bookSpringRepository.deleteById(bookId.value());
        } catch (EmptyResultDataAccessException exception) {
            throw new BookNotFoundException(bookId.value());
        }
    }

    @Override
    public List<BookView_1> loadAllView_1() {
        return bookSpringRepository.findAllAsView_1();
    }

    @Override
    public BookView_1 loadBookByIdView_1(UUID bookId) {
        return bookSpringRepository.findByIdAsView_1(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
    }
}
