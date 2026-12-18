import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * A generic, file-backed CRUD repository.
 *
 * T must implement Identifiable (so the repository knows how to find
 * items by id) and Serializable (so it can write/read them to/from disk).
 * One Repository<Book>, Repository<Member> and Repository<Transaction>
 * are created in LibraryService - the same class handles all three
 * entity types, which is the whole point of using generics here.
 */
public class Repository<T extends Identifiable> {

    private final List<T> items = new ArrayList<>();
    private final String fileName;

    public Repository(String fileName) {
        this.fileName = fileName;
        load();
    }

    public synchronized void add(T item) {
        items.add(item);
    }

    public synchronized boolean removeById(int id) {
        return items.removeIf(item -> item.getId() == id);
    }

    public synchronized Optional<T> findById(int id) {
        return items.stream()
                     .filter(item -> item.getId() == id)
                     .findFirst();
    }

    public synchronized List<T> findAll() {
        return new ArrayList<>(items);
    }

    /** Generic search: caller supplies the matching rule via a lambda/Predicate. */
    public synchronized List<T> findBy(java.util.function.Predicate<T> predicate) {
        return items.stream().filter(predicate).collect(Collectors.toList());
    }

    public synchronized int nextId() {
        return items.stream().mapToInt(Identifiable::getId).max().orElse(0) + 1;
    }

    @SuppressWarnings("unchecked")
    public synchronized void load() {
        File file = new File(fileName);
        if (!file.exists()) return;

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<T> loaded = (List<T>) ois.readObject();
            items.clear();
            items.addAll(loaded);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Could not load " + fileName + ": " + e.getMessage());
        }
    }

    public synchronized void save() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileName))) {
            oos.writeObject(items);
        } catch (IOException e) {
            System.err.println("Could not save " + fileName + ": " + e.getMessage());
        }
    }
}
