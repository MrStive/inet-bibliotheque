package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.book.view.BookView.BookView_1;
import java.util.List;
import java.util.UUID;

public interface BookRepository {

    void insert(Book value);

    void update(Book value);

    void deleteOrphanCopies(BookId bookId, List<CopyId> orphanCopyIds);

    Book findById(BookId bookId);

    Book findById(BookId bookId, CopyId copyId);

    void deleteById(BookId bookId);

    List<BookView_1> loadAllView_1();

    BookView_1 loadBookByIdView_1(UUID bookId);
}
