# MetroPlanner

## Introduction

MetroPlanner is first and foremost a trip planner for the average commuter,
which can be used to navigate between any two stations on the Metrolink network.
After the user inputs their departure and arrival stations, the
program will calculate and display the ideal series of trains to catch to complete the journey.
For an engineer, the program can also identify segments of track
where trains are running much slower than their physical arrangement could theoretically allow,
such that they might be able to target those areas for efficiency improvements.
Even a developer could use the program to perform a sanity-check
on Metrolink's publicly available GTFS dataset, by verifying that all stations
form a strongly connected graph.

## Running the code

On macOS:

```sh
chmod +x ./gradlew
./gradlew run
```

Or on Windows:

```sh
.\gradlew.bat run
```

This will automatically download and load the required libaries and configuration.

## Javadoc

See [here](https://github.com/tahiwg/cs62finalproject/blob/main/app/build/docs/javadoc).
You can regenerate the documentation with `./gradlew javadoc`.

## Command-line argument guide

Arguments must be passed using Gradle's `--args` syntax.

- Testing the network for strong connectivity

```sh
./gradlew run --args='connect'
```

- Navigating between stations

Station names are listed in `./stations.txt` for convenience.

```sh
# navigate [from] [to]
./gradlew run --args='navigate Claremont Oxnard'
```

- Identifying inefficient station links

```sh
./gradlew run --args='optimize'
```
