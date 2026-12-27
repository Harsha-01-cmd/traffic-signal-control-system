# Contributing

## Requirements

- Java 17 or later
- Maven 3.8 or later (optional if compiling directly with `javac`)

## Development checks

Compile the application:

```bash
mvn clean compile
```

Run the demo:

```bash
mvn exec:java -Dexec.mainClass="org.example.Main"
```

Keep state transitions explicit, validate configuration at the boundary, and avoid allowing conflicting directions to show green at the same time. Keep changes focused and use descriptive commit messages.
