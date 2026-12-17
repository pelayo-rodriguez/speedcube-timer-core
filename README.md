# speedcube-timer-core

This library contains the domain shared by the SpeedCube Timer apps for Android and iOS, it includes:

- Solves: The raw time plus penalty and the effective time used in the statistics.
- Averages: Trimmed Average of N, Mean of N, best time and best AoN with a sliding window.
- Inspection: The warnings at 7 and 3 seconds left, +2 and DNF.

Targets JVM for the Android app and `iosArm64` and `iosSimulatorArm64` for iOS.

## Building and testing

You will need Gradle and JDK 27

```sh
./gradlew jvmTest
```

For iOS (needs a Mac with Xcode):

```sh
./gradlew iosSimulatorArm64Test
./gradlew assembleSpeedCubeTimerCoreReleaseXCFramework
```

## License

[Apache 2.0.](LICENSE)
