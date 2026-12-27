package trafficsignalcontrolsystem;

import trafficsignalcontrolsystem.enums.Direction;
import trafficsignalcontrolsystem.observer.TrafficObserver;
import trafficsignalcontrolsystem.states.intersection.IntersectionState;
import trafficsignalcontrolsystem.states.intersection.NorthSouthGreenState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class IntersectionController implements Runnable {
    private final int id;
    private final Map<Direction, TrafficLight> trafficLights;
    private volatile IntersectionState currentState;
    private final long greenDuration;
    private final long yellowDuration;
    private volatile boolean running = true;
    private volatile Thread workerThread;

    // Private constructor to be used by the builder
    private IntersectionController(int id, Map<Direction, TrafficLight> trafficLights, long greenDuration, long yellowDuration) {
        this.id = id;
        this.trafficLights = trafficLights;
        this.greenDuration = greenDuration;
        this.yellowDuration = yellowDuration;
        // Initial state for the intersection
        this.currentState = new NorthSouthGreenState();
    }

    public int getId() { return id; }
    public long getGreenDuration() { return greenDuration; }
    public long getYellowDuration() { return yellowDuration; }
    public TrafficLight getLight(Direction direction) { return trafficLights.get(direction); }

    public void setState(IntersectionState state) {
        this.currentState = Objects.requireNonNull(state, "state");
    }

    public synchronized void start() {
        if (workerThread != null && workerThread.isAlive()) {
            throw new IllegalStateException("Intersection is already running");
        }
        running = true;
        workerThread = new Thread(this, "intersection-" + id);
        workerThread.start();
    }

    public void stop() {
        this.running = false;
        Thread worker = workerThread;
        if (worker != null) {
            worker.interrupt();
        }
    }

    @Override
    public void run() {
        workerThread = Thread.currentThread();
        try {
            while (running) {
                currentState.handle(this);
            }
        } catch (InterruptedException e) {
            running = false;
            Thread.currentThread().interrupt();
            System.out.println("Intersection " + id + " was interrupted.");
        } finally {
            workerThread = null;
        }
    }

    // --- Builder Pattern Starts Here ---
    public static class Builder {
        private final int id;
        private long greenDuration = 5000; // default 5s
        private long yellowDuration = 2000; // default 2s
        private final List<TrafficObserver> observers = new ArrayList<>();

        public Builder(int id) {
            if (id <= 0) {
                throw new IllegalArgumentException("Intersection id must be positive");
            }
            this.id = id;
        }

        public Builder withDurations(long green, long yellow) {
            if (green <= 0 || yellow <= 0) {
                throw new IllegalArgumentException("Signal durations must be positive");
            }
            this.greenDuration = green;
            this.yellowDuration = yellow;
            return this;
        }

        public Builder addObserver(TrafficObserver observer) {
            if (observer == null) {
                throw new IllegalArgumentException("Observer must not be null");
            }
            this.observers.add(observer);
            return this;
        }

        public IntersectionController build() {
            Map<Direction, TrafficLight> lights = new HashMap<>();
            for (Direction dir : Direction.values()) {
                TrafficLight light = new TrafficLight(id, dir);
                // Attach all registered observers to each light
                observers.forEach(light::addObserver);
                lights.put(dir, light);
            }
            return new IntersectionController(id, lights, greenDuration, yellowDuration);
        }
    }
}
