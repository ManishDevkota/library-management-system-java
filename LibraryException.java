/**
 * Base class for every custom, checked exception in this project.
 * Using a checked exception forces every caller to explicitly handle
 * (or declare) library-specific error conditions, which is the point
 * of this demo: it shows deliberate exception design, not just reuse
 * of built-in exceptions.
 */
public class LibraryException extends Exception {
    public LibraryException(String message) {
        super(message);
    }
}
