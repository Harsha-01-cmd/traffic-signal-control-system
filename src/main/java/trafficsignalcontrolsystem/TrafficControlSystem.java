package trafficsignalcontrolsystem;

import trafficsignalcontrolsystem.observer.CentralMonitor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TrafficControlSystem {
    private static final TrafficControlSystem INSTANCE = new TrafficControlSystem();
    private final List<IntersectionController> intersections = new ArrayList<>();
    private ExecutorService executorService;
    private boolean started;
    private boolean stopped;

    private TrafficControlSystem() {}

    public static TrafficControlSystem getInstance() {
        return INSTANCE;
    }

    public synchronized void addIntersection(int intersectionId, int greenDuration, int yellowDuration) {
        if (started || stopped) {
            throw new IllegalStateException("Intersections can only be added before the system starts");
        }
        if (intersections.stream().anyMatch(intersection -> intersection.getId() == intersectionId)) {
            throw new IllegalArgumentException("Intersection id already exists: " + intersectionId);
        }
        IntersectionController intersection = new IntersectionController.Builder(intersectionId)
                .withDurations(greenDuration, yellowDuration)
                .addObserver(new CentralMonitor())
                .build();
        intersections.add(intersection);
    }

    public synchronized void startSystem() {
        if (stopped) {
            throw new IllegalStateException("A stopped traffic control system cannot be restarted");
        }
        if (started) {
            return;
        }
        if (intersections.isEmpty()) {
            System.out.println("No intersections to manage. System not starting.");
            return;
        }
        System.out.println("--- Starting Traffic Control System ---");
        executorService = Executors.newFixedThreadPool(intersections.size());
        intersections.forEach(executorService::submit);
        started = true;
    }

    public synchronized void stopSystem() {
        if (stopped) {
            return;
        }
        stopped = true;
        System.out.println("\n--- Shutting Down Traffic Control System ---");
        intersections.forEach(IntersectionController::stop);
        if (executorService == null) {
            System.out.println("Traffic control system was not running.");
            return;
        }
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        started = false;
        System.out.println("All intersections stopped. System shut down.");
    }
}
