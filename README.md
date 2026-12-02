# Fullerton_Robot (fRobot) — C02 Runnable Subsystem

## Build and run (>=Java 21)

```sh
mkdir -p build
find src -name '*.java' | sort > sources.txt
javac --release 21 -Xlint:all -d build @sources.txt
java -cp build frobot.demo.fRobotDemo
```

Requires JDK 21 or newer with `--release 21`. No external dependencies. Remove old build output before rebuilding if necessary. The demonstration uses a fixed clock and fictional users/Robot 003, not a live campus robot. The source is not safe for use with physical hardware or production infrastructure.

## Run Tests

```sh
mkdir -p build
find src tests -name '*.java' | sort > sources.txt
javac --release 21 -Xlint:all -d build @sources.txt
java -cp build frobot.testing.fRobotTestRunner
```