package trafficsignalcontrolsystem;

import trafficsignalcontrolsystem.enums.Direction;
import trafficsignalcontrolsystem.enums.LightColor;
import trafficsignalcontrolsystem.observer.TrafficObserver;

import java.util.ArrayList;
import java.util.List;

public final class TrafficSignalSystemChecks {
    private TrafficSignalSystemChecks() {}

    public static void main(String[] args) {
        verifiesSignalTransitionsAndObserverNotifications();
        verifiesIntersectionConfiguration();
        System.out.println("Traffic signal system checks passed.");
    }

    private static void verifiesSignalTransitionsAndObserverNotifications() {
        TrafficLight light = new TrafficLight(7, Direction.NORTH);
        List<LightColor> notifications = new ArrayList<>();
        TrafficObserver observer = (intersectionId, direction, color) -> {
            check(intersectionId == 7, "Observer received the wrong intersection id");
            check(direction == Direction.NORTH, "Observer received the wrong direction");
            notifications.add(color);
        };

        check(light.getCurrentColor() == LightColor.RED, "A new light should start red");
        light.addObserver(observer);
        light.addObserver(observer);
        light.startGreen();
        light.transition();
        light.transition();

        check(notifications.equals(List.of(
                LightColor.GREEN,
                LightColor.YELLOW,
                LightColor.RED
        )), "Light transitions should notify observers once per color change");

        light.removeObserver(observer);
        light.startGreen();
        check(notifications.size() == 3, "Removed observers must not receive updates");
    }

    private static void verifiesIntersectionConfiguration() {
        expectIllegalArgument(() -> new IntersectionController.Builder(0));
        expectIllegalArgument(() -> new IntersectionController.Builder(1).withDurations(0, 100));
        expectIllegalArgument(() -> new IntersectionController.Builder(1).withDurations(100, -1));

        IntersectionController controller = new IntersectionController.Builder(4)
                .withDurations(1_000, 250)
                .build();

        check(controller.getId() == 4, "Intersection id should be retained");
        check(controller.getGreenDuration() == 1_000, "Green duration should be retained");
        check(controller.getYellowDuration() == 250, "Yellow duration should be retained");
        for (Direction direction : Direction.values()) {
            check(controller.getLight(direction).getCurrentColor() == LightColor.RED,
                    "Every light should begin red");
        }
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
