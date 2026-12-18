import java.io.Serializable;
import java.time.LocalDate;

public class Transaction implements Identifiable, Serializable {
    private static final long serialVersionUID = 1L;

    public static final double FINE_PER_DAY = 5.0; // currency units per day late
    public static final int LOAN_PERIOD_DAYS = 14;

    private int id;
    private int bookId;
    private int memberId;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate; // null while the book is still out
    private double fineAmount;

    public Transaction(int id, int bookId, int memberId) {
        this.id = id;
        this.bookId = bookId;
        this.memberId = memberId;
        this.issueDate = LocalDate.now();
        this.dueDate = issueDate.plusDays(LOAN_PERIOD_DAYS);
        this.returnDate = null;
        this.fineAmount = 0.0;
    }

    @Override
    public int getId() { return id; }

    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFineAmount() { return fineAmount; }

    public boolean isReturned() { return returnDate != null; }

    public boolean isOverdue() {
        LocalDate referenceDate = (returnDate != null) ? returnDate : LocalDate.now();
        return referenceDate.isAfter(dueDate);
    }

    /** Marks the book as returned today and calculates any late fine. */
    public double markReturned() {
        this.returnDate = LocalDate.now();
        long lateDays = java.time.temporal.ChronoUnit.DAYS.between(dueDate, returnDate);
        this.fineAmount = (lateDays > 0) ? lateDays * FINE_PER_DAY : 0.0;
        return this.fineAmount;
    }

    @Override
    public String toString() {
        String status = isReturned() ? ("returned on " + returnDate) : "not yet returned";
        return String.format("[%d] BookID:%d MemberID:%d issued:%s due:%s (%s) fine:%.2f",
                id, bookId, memberId, issueDate, dueDate, status, fineAmount);
    }
}
