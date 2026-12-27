package trafficsignalcontrolsystem;

import trafficsignalcontrolsystem.enums.Direction;
import trafficsignalcontrolsystem.enums.LightColor;
import trafficsignalcontrolsystem.observer.TrafficObserver;
import trafficsignalcontrolsystem.states.light.GreenState;
import trafficsignalcontrolsystem.states.light.RedState;
import trafficsignalcontrolsystem.states.light.SignalState;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class TrafficLight {
    private final Direction direction;
    private volatile LightColor currentColor;
    private volatile SignalState currentState;
    private volatile SignalState nextState;
    private final CopyOnWriteArrayList<TrafficObserver> observers = new CopyOnWriteArrayList<>();
    private final int intersectionId;

    public TrafficLight(int intersectionId, Direction direction) {
        this.intersectionId = intersectionId;
        this.direction = Objects.requireNonNull(direction, "direction");
        this.currentState = new RedState(); // Default state is Red
        this.currentState.handle(this);
    }

    // This is called by the IntersectionController to initiate a G-Y-R cycle
    public void startGreen() {
        this.currentState = new GreenState();
        this.currentState.handle(this);
    }

    // This is called by the IntersectionController to transition from G->Y or Y->R
    public void transition() {
        SignalState next = nextState;
        if (next == null) {
            throw new IllegalStateException("No next signal state has been configured");
        }
        this.currentState = next;
        this.currentState.handle(this);
    }

    public void setColor(LightColor color) {
        Objects.requireNonNull(color, "color");
        if (this.currentColor != color) {
            this.currentColor = color;
            notifyObservers();
        }
    }

    public void setNextState(SignalState state) {
        this.nextState = Objects.requireNonNull(state, "state");
    }

    public LightColor getCurrentColor() {
        return currentColor;
    }

    public Direction getDirection() {
        return direction;
    }

    // Observer pattern methods
    public void addObserver(TrafficObserver observer) {
        observers.addIfAbsent(Objects.requireNonNull(observer, "observer"));
    }

    public void removeObserver(TrafficObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (TrafficObserver observer : observers) {
            observer.update(intersectionId, direction, currentColor);
        }
    }
}