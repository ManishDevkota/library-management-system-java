public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("\"" + title + "\" has no available copies right now");
    }
}
