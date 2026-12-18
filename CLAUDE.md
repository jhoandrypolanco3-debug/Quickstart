# BioBuzz FTC robot code (2026–2027 BIOBUZZ season)

Full reference (library APIs, links, templates): **doc/FTC-REFERENCE.md** — read it before writing robot code.

## Stack
- FTC SDK 12.0 · Java 1.8 (no `var`, records, or switch expressions) · AGP 8.13.2 / Gradle 9.1
- Pedro Pathing 3.0.2 (`com.pedropathing:revhub`) + AutoTune 1.0.3 (`com.pedropathing:tuning`)
- Panels 1.0.20 dashboard (`com.bylazar:fullpanels`)
- Not used: Road Runner, FTC Dashboard, FTCLib, NextFTC, Pedro Ivy

## Build
```bash
./gradlew :TeamCode:compileDebugJavaWithJavac --offline -q   # quick compile check
./gradlew :TeamCode:assembleDebug                            # APK
```
Only edit code under `TeamCode/`. Don't edit `build.common.gradle`, `FtcRobotController/`, or the root `build.gradle`.

## Code rules for this project
- Pedro 3 is a rewrite. Don't use Pedro 1.x/2.x APIs from older tutorials (no `FollowerBuilder`, `followPath`, `BezierLine`, `PathChain`, `getPose`).
  Use `new Follower(localizer, drivetrain, new Foresight(cfg))`, `follower.follow(path)`, `Paths.line/curve/through/path`, `follower.pose()`.
  Call `follower.update()` every loop.
- Pedro coordinates: inches and radians. Origin is the bottom-left corner, +x right, +y up, CCW heading positive.
- Panels online docs show an old API (`com.bylazar.ftcontrol...`). Use `PanelsTelemetry.INSTANCE`, `PanelsField.INSTANCE`, and `com.bylazar.configurables.annotations.Configurable`.
- Tunables are `public static` non-final fields in `@Configurable` classes (shooter values live in `ShooterConstants`).
- Telemetry goes to `new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry)`.
- Optional hardware uses null-returning "safe get" helpers. Hardware names: frontLeft/frontRight/backLeft/backRight, shooter1 (or shooter), shooter2, intake, transfer, axonServo.
- SDK 12 AprilTags: detections are `AprilTagSingleDetection` or `AprilTagClusterDetection`. Check the type before casting. BIOBUZZ uses clusters only, and the tags move.
- When unsure of a library signature, check the jar in `~/.gradle/caches/modules-2/files-2.1/` (doc/FTC-REFERENCE.md §7), not memory or old docs.

## Robot Wi-Fi pages (Control Hub)
- Panels: http://192.168.43.1:8001
- Pedro AutoTune: http://192.168.43.1:10158
