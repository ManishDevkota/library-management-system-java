import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * All business rules live here. The GUI never touches the repositories
 * directly - it only calls LibraryService - which keeps the three Swing
 * panels thin and testable.
 */
public class LibraryService {

    private final Repository<Book> bookRepo = new Repository<>("books.dat");
    private final Repository<Member> memberRepo = new Repository<>("members.dat");
    private final Repository<Transaction> transactionRepo = new Repository<>("transactions.dat");

    // ---------------- Books ----------------

    public Book addBook(String title, String author, String isbn, String category, int copies)
            throws DuplicateEntryException {
        boolean duplicateIsbn = bookRepo.findBy(b -> b.getIsbn().equalsIgnoreCase(isbn)).size() > 0;
        if (duplicateIsbn) {
            throw new DuplicateEntryException("A book with ISBN " + isbn + " already exists");
        }
        Book book = new Book(bookRepo.nextId(), title, author, isbn, category, copies);
        bookRepo.add(book);
        bookRepo.save();
        return book;
    }

    public void removeBook(int id) throws BookNotFoundException {
        if (!bookRepo.removeById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepo.save();
    }

    public List<Book> getAllBooks() {
        return bookRepo.findAll().stream()
                .sorted(Comparator.comparing(Book::getTitle))
                .collect(Collectors.toList());
    }

    public List<Book> searchBooks(String keyword) {
        String k = keyword.toLowerCase();
        return bookRepo.findBy(b ->
                b.getTitle().toLowerCase().contains(k) ||
                b.getAuthor().toLowerCase().contains(k) ||
                b.getIsbn().toLowerCase().contains(k)
        );
    }

    // ---------------- Members ----------------

    public Member addMember(String name, String email, String phone) {
        Member member = new Member(memberRepo.nextId(), name, email, phone);
        memberRepo.add(member);
        memberRepo.save();
        return member;
    }

    public void removeMember(int id) throws MemberNotFoundException {
        if (!memberRepo.removeById(id)) {
            throw new MemberNotFoundException(id);
        }
        memberRepo.save();
    }

    public List<Member> getAllMembers() {
        return memberRepo.findAll().stream()
                .sorted(Comparator.comparing(Member::getName))
                .collect(Collectors.toList());
    }

    // ---------------- Issue / Return ----------------

    public Transaction issueBook(int bookId, int memberId)
            throws BookNotFoundException, MemberNotFoundException, BookNotAvailableException {

        Book book = bookRepo.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        memberRepo.findById(memberId).orElseThrow(() -> new MemberNotFoundException(memberId));

        if (!book.isAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepo.save();

        Transaction txn = new Transaction(transactionRepo.nextId(), bookId, memberId);
        transactionRepo.add(txn);
        transactionRepo.save();
        return txn;
    }

    public double returnBook(int transactionId) throws TransactionNotFoundException, BookNotFoundException {
        Transaction txn = transactionRepo.findById(transactionId)
                .filter(t -> !t.isReturned())
                .orElseThrow(() -> new TransactionNotFoundException(transactionId));

        double fine = txn.markReturned();
        transactionRepo.save();

        Book book = bookRepo.findById(txn.getBookId()).orElseThrow(() -> new BookNotFoundException(txn.getBookId()));
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepo.save();

        return fine;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepo.findAll().stream()
                .sorted(Comparator.comparing(Transaction::getId).reversed())
                .collect(Collectors.toList());
    }

    public List<Transaction> getActiveTransactions() {
        return transactionRepo.findBy(t -> !t.isReturned());
    }

    public List<Transaction> getOverdueTransactions() {
        return transactionRepo.findBy(t -> !t.isReturned() && t.isOverdue());
    }

    /** Used by BooksPanel/MembersPanel dropdowns. */
    public Optional<Book> findBook(int id) { return bookRepo.findById(id); }
    public Optional<Member> findMember(int id) { return memberRepo.findById(id); }

    /** Called by the auto-save background thread. */
    public synchronized void saveAll() {
        bookRepo.save();
        memberRepo.save();
        transactionRepo.save();
    }
}
