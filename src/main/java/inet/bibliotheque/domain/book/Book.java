package inet.bibliotheque.domain.book;

import inet.bibliotheque.domain.loans.Loan;
import inet.bibliotheque.domain.user.UserIdentifier;
import lombok.Getter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Getter
public final class Book {

    private final BookId id;
    private String title;
    private String author;
    private LocalDate publicationDate;
    private String summary;
    private List<Copy> copies;
    private int minThreshold;

    private Book(
            BookId id,
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            List<Copy> copies,
            int minThreshold) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.publicationDate = publicationDate;
        this.summary = summary;
        this.copies = new ArrayList<>(copies);
        this.minThreshold = minThreshold;
    }

    public static Book create(
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            int totalCopies,
            int minThreshold) {
        validatePublicationDate(publicationDate);
        validateThreshold(totalCopies, minThreshold);
        return new Book(
                new BookId(),
                normalize(title),
                normalize(author),
                publicationDate,
                normalize(summary),
                buildAvailableCopies(totalCopies),
                minThreshold);
    }

    public static Book reconstitute(
            BookId id,
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            List<Copy> copies,
            int minThreshold) {
        validatePublicationDate(publicationDate);
        validateThreshold(copies.size(), minThreshold);
        return new Book(
                Objects.requireNonNull(id, "id must not be null"),
                normalize(title),
                normalize(author),
                publicationDate,
                normalize(summary),
                List.copyOf(Objects.requireNonNull(copies, "copies must not be null")),
                minThreshold);
    }

    public static Book reconstitute(
            BookId id,
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            int totalCopies,
            int minThreshold) {
        return reconstitute(id, title, author, publicationDate, summary, buildAvailableCopies(totalCopies), minThreshold);
    }

    public static Book of(
            BookId id,
            String title,
            String author,
            LocalDate publicationDate,
            String summary,
            int totalCopies,
            int minThreshold) {
        return reconstitute(id, title, author, publicationDate, summary, totalCopies, minThreshold);
    }

    public void updateDetails(
            String newTitle,
            String newAuthor,
            LocalDate newPublicationDate,
            String newSummary,
            int newMinThreshold) {
        validatePublicationDate(newPublicationDate);
        this.title = normalize(newTitle);
        this.author = normalize(newAuthor);
        this.publicationDate = newPublicationDate;
        this.summary = normalize(newSummary);
        this.minThreshold = newMinThreshold;
    }

    public void updateTotalCopies(int newTotalCopies) {
        if (newTotalCopies < 1) {
            throw new IllegalArgumentException("totalCopies must be greater than or equal to 1");
        }
        validateThreshold(newTotalCopies, minThreshold);
        if (newTotalCopies < getBorrowedCopiesCount()) {
            throw new InvalidCopyCountException(newTotalCopies, getBorrowedCopiesCount());
        }
        this.copies = resizeCopies(newTotalCopies);
    }

    public Loan borrow(UserIdentifier userIdentifier) {
        Objects.requireNonNull(userIdentifier, "userIdentifier must not be null");
        validateBorrow();
        Copy availableCopy = copies.stream()
                .filter(Copy::isAvailable)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("available copy not found"));
        availableCopy.borrow();
        return Loan.borrow(id, availableCopy.getId(), userIdentifier);
    }

    public boolean hasCopy(CopyId copyId) {
        Objects.requireNonNull(copyId, "copyId must not be null");
        return copies.stream().anyMatch(copy -> copy.getId().equals(copyId));
    }

    public void returnCopy(CopyId copyId) {
        Objects.requireNonNull(copyId, "copyId must not be null");
        Copy borrowedCopy = copies.stream()
                .filter(copy -> copy.getId().equals(copyId))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("copy not found for id " + copyId.value()));
        borrowedCopy.returnCopy();
    }

    public List<CopyId> getOrphanCopyIds(List<Copy> currentCopies) {
        List<UUID> currentCopyIds = currentCopies.stream()
                .map(copy -> copy.getId().value())
                .toList();
        return copies.stream()
                .map(Copy::getId)
                .filter(copyId -> !currentCopyIds.contains(copyId.value()))
                .toList();
    }

    public int getTotalCopies() {
        return copies.size();
    }

    public int getBorrowedCopiesCount() {
        return (int) copies.stream()
                .filter(copy -> copy.getStatus() == CopyStatus.BORROW)
                .count();
    }

    private void validateBorrow() {
        long availableCopies = copies.stream().filter(Copy::isAvailable).count();
        if (availableCopies <= minThreshold) {
            throw new BookMinimumThresholdReachedException();
        }
    }

    private List<Copy> resizeCopies(int newTotalCopies) {
        if (newTotalCopies == copies.size()) {
            return new ArrayList<>(copies);
        }
        if (newTotalCopies > copies.size()) {
            List<Copy> resizedCopies = new ArrayList<>(copies);
            resizedCopies.addAll(buildAvailableCopies(newTotalCopies - copies.size()));
            return resizedCopies;
        }

        int copiesToRemove = copies.size() - newTotalCopies;
        List<Copy> resizedCopies = new ArrayList<>(copies);
        for (int index = resizedCopies.size() - 1; index >= 0 && copiesToRemove > 0; index--) {
            if (resizedCopies.get(index).isAvailable()) {
                resizedCopies.remove(index);
                copiesToRemove--;
            }
        }
        if (copiesToRemove > 0) {
            throw new InvalidCopyCountException(newTotalCopies, getBorrowedCopiesCount());
        }
        return resizedCopies;
    }

    private static List<Copy> buildAvailableCopies(int totalCopies) {
        List<Copy> copies = new ArrayList<>(totalCopies);
        for (int index = 0; index < totalCopies; index++) {
            copies.add(Copy.createAvailable());
        }
        return copies;
    }

    private static String normalize(String value) {
        return value == null ? null : value.trim();
    }

    private static void validatePublicationDate(LocalDate publicationDate) {
        Objects.requireNonNull(publicationDate, "publicationDate must not be null");
        if (publicationDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("publicationDate must not be in the future");
        }
    }

    private static void validateThreshold(int totalCopies, int minThreshold) {
        if (minThreshold > totalCopies) {
            throw new IllegalArgumentException("minThreshold must be less than or equal to totalCopies");
        }
    }
}
