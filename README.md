# speedcube-timer-core

This library contains the domain for the SpeedCube Timer apps ([Android](https://play.google.com/store/apps/details?id=com.projects.pelayo.speedcubetimer) and [iOS](https://apps.apple.com/app/speedcube-timer-app/id6758778843)), with more than 1.7 million downloads. Written in Kotlin Multiplatform, so both apps get the same results.

- Solves: The raw time plus penalty and the effective time used in the statistics.
- Averages: Trimmed Average of N, Mean of N, best time and best AoN with a sliding window.
- Inspection: The warnings at 7 and 3 seconds left, +2 and DNF.

Targets JVM for the Android app and `iosArm64` and `iosSimulatorArm64` for iOS.

## Usage

```kotlin
val times = SolveTimes.of(
    listOf(
        Solve(12340, Penalty.NONE),
        Solve(11020, Penalty.PLUS_TWO),
        Solve(10500, Penalty.NONE),
        Solve(9870, Penalty.DNF),
        Solve(11950, Penalty.NONE),
    )
)

WcaAverages.averageOfLast(5, times) // Time(ms=12437)
WcaAverages.best(times) // Time(ms=10500)
InspectionRules.of(15)?.penalty(16000) // PLUS_TWO
```
Times are in milliseconds, an average is `null` when there are not enough times and DNF when there are too many DNFs.

## Building and testing

You will need JDK 17 or later, Gradle will download JDK 27 if you don't have it

```sh
./gradlew jvmTest
```

For iOS (needs a Mac with Xcode):

```sh
./gradlew iosSimulatorArm64Test
./gradlew assembleSpeedCubeTimerCoreReleaseXCFramework
```

The expected results are in `cases/`, as JSON, so other platforms can run the same tests.

## License

[GPLv3 or later.](LICENSE)
