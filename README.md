# Parallel Pathfinding on a Grid (Java)

CS471 Parallel Processing project: shortest paths (BFS) on a 2D grid with obstacles,
then many independent path requests solved in parallel with `ExecutorService` + `Callable<Path>` + `Future`.

## Structure
| Package | Responsibility |
|---|---|
| `model` | `Cell`, `Grid`, `Path`, `PathRequest` (data only) |
| `algorithm` | `PathFinder` interface, `BFSPathFinder` |
| `engine` | `RequestProcessor`, `SequentialEngine`, `ParallelPathfindingEngine` |
| `experiment` | `GridGenerator`, `RequestGenerator`, `PathfindingExperiment` (benchmark) |
| `util` | `PathValidator` |
| `gui` | `PathfindingGui` (bonus Swing visualizer) |

## Run (Maven, Java 17+)
```
mvn test                              # unit tests
mvn compile exec:java                 # full benchmark -> data/results.csv
mvn compile exec:java -Dexec.args=demo
mvn compile exec:java -Dexec.args=gui
```

## Run (plain javac)
```
javac -d out $(find src/main -name "*.java")      # Linux/Mac
java -cp out pathfinding.Main                     # benchmark
java -cp out pathfinding.Main demo
java -cp out pathfinding.Main gui
```
On Windows PowerShell:
```
javac -d out (Get-ChildItem -Recurse src/main -Filter *.java).FullName
```

## Design notes
- `Grid` is read-only after construction, and `BFSPathFinder` keeps all its state in local variables,
  so independent requests can run on different threads with no locks.
- Results are collected in request order via the `Future` list, so parallel output equals sequential output.
- Benchmark: 2 warm-up runs, then averaged timed runs; reports speedup and throughput (requests/s);
  every parallel result is compared with the sequential one and validated by `PathValidator`.
