public class TransactionNotFoundException extends LibraryException {
    public TransactionNotFoundException(int id) {
        super("No active transaction found with ID " + id);
    }
}
