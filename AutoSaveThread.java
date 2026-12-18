/**
 * A daemon background thread that periodically persists all repositories
 * to disk, independent of the Swing Event Dispatch Thread. This is the
 * project's multithreading demonstration: the GUI stays responsive while
 * this thread silently keeps the data files in sync every few seconds.
 */
public class AutoSaveThread extends Thread {

    private final LibraryService service;
    private final int intervalSeconds;
    private volatile boolean running = true;

    public AutoSaveThread(LibraryService service, int intervalSeconds) {
        super("AutoSaveThread");
        this.service = service;
        this.intervalSeconds = intervalSeconds;
        setDaemon(true); // let the JVM exit even if this thread is still running
    }

    public void stopRunning() {
        running = false;
        this.interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(intervalSeconds * 1000L);
                service.saveAll();
                System.out.println("[AutoSaveThread] Data saved at " + java.time.LocalTime.now().withNano(0));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
