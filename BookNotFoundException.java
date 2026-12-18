public class BookNotFoundException extends LibraryException {
    public BookNotFoundException(int id) {
        super("No book found with ID " + id);
    }
}
