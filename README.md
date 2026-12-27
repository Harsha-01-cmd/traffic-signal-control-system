# Traffic Signal Control System

A Java 17 low-level design project that simulates traffic lights at multiple intersections. It uses explicit signal/intersection states and observer notifications to model safe, observable traffic phases.

## Features

- North-South and East-West signal phases with green, yellow, and red lights
- Configurable green and yellow phase durations per intersection
- Concurrent operation of multiple intersections
- Observer notifications when a signal changes
- Graceful, repeatable system start and stop lifecycle
- Builder-based intersection configuration

## Design

The project applies the **State pattern** twice: light states encapsulate color transitions, while intersection states coordinate opposing directions and phase timing. The **Observer pattern** publishes each light change to monitors. `TrafficControlSystem` manages intersections and their worker threads.

```text
TrafficControlSystem
  └── IntersectionController (one worker per intersection)
       ├── NorthSouthGreenState <-> EastWestGreenState
       └── TrafficLight (NORTH, SOUTH, EAST, WEST)
            ├── GreenState -> YellowState -> RedState
            └── TrafficObserver -> CentralMonitor
```

## Requirements

- Java 17 or later
- Maven 3.8 or later

## Build and run

```bash
mvn clean compile
mvn exec:java -Dexec.mainClass="org.example.Main"
```

The demo runs two intersections briefly, prints monitor events, and shuts the system down. To use the Maven command exactly as shown, Maven's Exec plugin may be invoked directly; alternatively, compile and run with a JDK:

```bash
javac --release 17 -d target/classes $(find src/main/java -name "*.java")
java -cp target/classes org.example.Main
```

## Configure an intersection

```java
IntersectionController intersection = new IntersectionController.Builder(1)
        .withDurations(5_000, 2_000)
        .addObserver(new CentralMonitor())
        .build();
```

Durations are in milliseconds. Each phase enables one opposing pair (North-South or East-West) while the other pair stays red.

## Source

The initial design is based on the [traffic signal control system example](https://github.com/ashishps1/awesome-low-level-design/tree/main/solutions/java/src/trafficsignalcontrolsystem) from `awesome-low-level-design`; this repository adapts it to a standalone Java project.
