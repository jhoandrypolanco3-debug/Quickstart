# FTC Programming Reference — BioBuzz Quickstart

Reference for writing and updating robot code in this project. Everything in the
**API** sections was checked against the library jars actually used by this build
(Gradle cache, 2026-12-18). The online docs for Pedro and Panels are sometimes older
or newer than the versions here: **when the docs and this file disagree, trust the jar**
(see "Checking a library API yourself" at the end).

---

## 1. What this project uses

| Piece | Version | Gradle coordinate | Where it's declared |
|---|---|---|---|
| FTC SDK | 12.0 (versionCode 63) | `org.firstinspires.ftc:*:12.0.0` (RobotCore, Hardware, Vision, FtcCommon, …) | `build.dependencies.gradle` |
| Pedro Pathing (path follower) | 3.0.2 | `com.pedropathing:revhub:3.0.2` (pulls in `com.pedropathing:core:3.0.2`) | `build.dependencies.gradle` |
| Pedro AutoTune (tuning web page) | 1.0.3 | `com.pedropathing:tuning:1.0.3` (pulls in Dairy **Sloth** 0.3.2 for class scanning) | `build.dependencies.gradle` |
| Panels (web dashboard) | 1.0.20 | `com.bylazar:fullpanels:1.0.20` (telemetry, configurables, field, graph, gamepad, limelight proxy, camera stream, …) | `TeamCode/build.gradle` |
| Android Gradle Plugin / Gradle | 8.13.2 / 9.1 | — | `build.gradle`, `gradle/wrapper` |
| Java level | 1.8 source/target (no `var`, no records, no switch expressions) | — | `build.common.gradle` |

Maven repos: `https://repo.dairy.foundation/releases/` (Pedro, Sloth) and
`https://mymaven.bylazar.com/releases` (Panels).

Season: **BIOBUZZ 2026–2027**. Not used here (even if cached on this Mac from other
projects): Road Runner, FTC Dashboard (acmerobotics), FTCLib, NextFTC, Pedro **Ivy**
(the command framework the Pedro auto docs use — it is *not* a dependency of this project).

---

## 2. Project layout

```
TeamCode/src/main/java/org/firstinspires/ftc/teamcode/
  BioBuzzTeleOp.java       TeleOp "BioBuzz TeleOp 0.1" — mecanum drive, 2-wheel PIDF shooter, intake/transfer, Axon gate
  ShooterPIDFTuner.java    TeleOp "DEBUG Shooter PIDF Tuner" — tune shooter P/I/D/F/RPM live (gamepad or Panels)
  ShooterConstants.java    @Configurable shooter values shared by the two OpModes above
  HiveAim.java             @Configurable HIVE aim: target CELL position, shooter direction, aim offset, turn controller
  ShootingZones.java       @Configurable field rectangles (red coords), each with S1/S2 RPM + extra aim offset
  PoseStorage.java         static pose + alliance handed from AUTO to TeleOp
  Shooter.java             AUTO scoring hardware: flywheels, intake, transfer, Axon gate (shoots like TeleOp's LB)
  auto/StartToParkAuto.java  AUTO "RED/BLUE Shoot then Park", LEFT/RIGHT start picked with the D-pad in INIT (RedStartToPark / BlueStartToPark set the alliance)
  pedro/Constants.java     Follower factory: Mecanum + Pinpoint + Foresight (Pinpoint and Foresight values come from AutoTune)
  pedro/Tuning.java        AutoTune procedures: 1. Mecanum, 2. Pinpoint, 3. Foresight, 4. Tests
  pedro/procedures/        Pedro AutoTune procedures copied from the Pedro Quickstart (don't edit unless needed)
FtcRobotController/.../external/samples/   FTC SDK sample OpModes (copy into TeamCode to use)
```

### Hardware configuration names used in code

| Name | Type | Notes |
|---|---|---|
| `frontLeft`, `frontRight`, `backLeft`, `backRight` | DcMotorEx | Drive. TeleOp sets FL/BL `FORWARD`, FR/BR `REVERSE`, then inverts drive, strafe and turn — so for Pedro the real "positive = forward" directions are most likely FL/BL `REVERSE`, FR/BR `FORWARD`. **Confirm with the AutoTune Mecanum Tuner.** |
| `shooter1` (falls back to `shooter`), `shooter2` | DcMotorEx | Flywheels, `RUN_USING_ENCODER` + hub velocity PIDF, 28 ticks/rev, 6000 RPM motors |
| `intake`, `transfer` | DcMotor | Open-loop power |
| `axonServo` | ServoImplEx | Gate between intake and shooter (0.5 closed, 0 open) |
| `pinpoint` | GoBildaPinpointDriver | Device type "goBILDA® Pinpoint Odometry Computer", on an I2C bus **other than 0**. Two goBILDA **4-bar** pods: forward pod → X port, strafe pod → Y port, sticker side up |

### Gamepad 1 map (BioBuzzTeleOp)

Left stick drive/strafe, right stick X turn, left-stick-button slow mode, RB toggle shooter,
dpad L/R ±RPM_STEP, LB (hold) shoot = gate open + feed, LT intake, RT reverse,
dpad up/down transfer only. Rumble when both wheels are within READY_TOLERANCE_RPM.
HIVE aim (needs the Pinpoint): hold A = robot turns to face our alliance's HIVE (left stick still drives).
It aims at the CELL on the robot's side of the HIVE: above the HIVE's middle line (red y > 70.75) the LEFT CELL
(red (57.5, 84)), below it the RIGHT CELL (red (57.5, 58)), switching only `HiveAim.CELL_SWITCH_MARGIN` past the line.
The alliance is picked once in init and never changes, so the HIVE and zones stay ours anywhere on the field.
BACK = reset pose to the AUTO start spot. During init: X = blue, B = red,
BACK = ignore the pose AUTO left (use the start spot). Pose comes from `PoseStorage` (written every AUTO loop).
If the robot turns away from the HIVE, set `HiveAim.TURN_REVERSED`; if the shooter is on the back, `SHOOTER_FACING_DEG = 180`.
Aim heading = direction to the CELL + `HiveAim.AIM_OFFSET_DEG` + the current zone's `aimOffsetDeg` (positive = further left).
Shooting zones (instead of an RPM-vs-distance regression): when the robot's center is inside a `ShootingZones.ZONES`
rectangle, the flywheels use that zone's RPM; outside every zone, the `ShooterConstants` defaults. dpad L/R changes the
RPM of the zone the robot is in. Zones are written in red coordinates and turned 180° for blue; first match wins,
with `HYSTERESIS_IN` so the speed doesn't flicker on an edge. Panels field draws the zones (current one in yellow).
Default red zones (drawn by the team on the Panels field): LEFT SIDE x 34–111, y 98–141.5 (above the HIVE, aims at
the LEFT CELL); RIGHT SIDE x 36–100, y 0–48 (below the HIVE, aims at the RIGHT CELL). Both span the whole HIVE frame,
across the center line. LEFT/RIGHT = as our drivers see it from behind our alliance wall, so the names mean the same
place for both alliances. Picture: open `doc/paths/shooting-zones.pp` in the visualizer (red zones, CELL aim points,
aim lines and a robot tour of four shooting spots). Update it when the zone numbers change.

### Project conventions (keep new code consistent)

- Tunable numbers are `public static` (not `final`) fields in a class marked `@Configurable`,
  so they show up in Panels → Configurables. Copy final values back into the source — live edits are lost on restart.
- Telemetry goes to both the Driver Station and Panels:
  `Telemetry tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);`
- Optional hardware is fetched with a try/catch "safe get" that returns `null`, then null-checked, so the OpMode still runs if a device is unplugged.
- Edge detection for buttons is done with `prevX` booleans (the SDK also offers `gamepad1.aWasPressed()` etc. — see sample `ConceptGamepadEdgeDetection`).
- OpMode groups: `"1. TELEOP"`, `"9. DEBUG"`.

---

## 3. FTC SDK 12.0 notes

- **Breaking change (AprilTag clusters):** `AprilTagProcessor.getDetections()` now returns
  `AprilTagDetection` objects that are either `AprilTagSingleDetection` or `AprilTagClusterDetection`.
  Check with `instanceof` and cast before reading fields. BIOBUZZ uses **clusters only**
  (a 4-tag cluster under each HIVE CELL; cluster origin = center of the CELL opening, good for aiming).
  BIOBUZZ tags **move**, so don't use them for absolute field localization. Cluster `metadata.name` starts with `R` or `B` (alliance).
- `AprilTagGameDatabase.getCurrentGameTagLibrary()` returns the BIOBUZZ tags.
- Drivers present in SDK 12.0: `GoBildaPinpointDriver`, `SparkFunOTOS`, `OctoQuad` (MK2 fw 3.1.0), `Limelight3A`, HuskyLens,
  `ColorBlobLocatorProcessor`, `PredominantColorProcessor` (vision), universal `IMU`.
- Motor velocity control: `DcMotorEx.setVelocity(ticksPerSec)` uses the hub's PIDF;
  set it with `setPIDFCoefficients(RunMode.RUN_USING_ENCODER, new PIDFCoefficients(p,i,d,f))`.
  Starting point: `F = 32767 / maxTicksPerSecond`, `P = 0.1·F`, `I = 0.1·P`, `D = 0`.
- Loop speed: enable bulk reads with `LynxModule.setBulkCachingMode(AUTO or MANUAL)` (sample `ConceptMotorBulkRead`).
- Useful samples in `FtcRobotController/.../external/samples/`: `ConceptAprilTag*` (updated for clusters),
  `RobotAutoDriveToAprilTagOmni`, `SensorGoBildaPinpoint`, `SensorSparkFunOTOS`, `SensorLimelight3A`,
  `ConceptVisionColorLocator_*`, `ConceptGamepadEdgeDetection`, `ConceptGamepadRumble`, `ConceptBlackboard`,
  `ConceptMotorBulkRead`, `RobotTeleopMecanumFieldRelativeDrive`.

---

## 4. Pedro Pathing 3.0.2 — API cheat sheet (checked against the jar)

### Coordinates
- Units: **inches** and **radians**. Origin at the **bottom-left corner** of the field (field ≈ 141.5 × 141.5 in).
- +x to the right, +y up the field, heading 0 = facing +x, counter-clockwise positive.
- From FTC SDK field coordinates (center origin): `new Pose(y + 72, 72 - x, heading - Math.PI / 2)`.

### BIOBUZZ field in Pedro coordinates (from the visualizer's field map and obstacles)
- Bottom wall (y = 0) = **audience side**. Left wall (x = 0) = **red alliance wall**. Red half x < 70.75, blue half x > 70.75.
- The field is **rotationally symmetric**: blue = red turned 180° around (70.75, 70.75), not mirrored.
  In code: `PoseFactory.degrees().rotateAround(70.75, 70.75, 180)`.
- **Red LOADING ZONE** (PARK zone): x 0–11.4, y ≈ 94.5–117.6. **Blue LOADING ZONE**: x ≈ 130–141.5, y ≈ 24–47.
- **HIVE** structure: center, about x 46–96, y 50–92 (the visualizer marks only its legs as obstacles: x 46–48.6 and 93.9–96.5).
  One frame holds two HIVES: **red = left half** (x ≈ 48–66), **blue = right half** (x ≈ 76–93). Each HIVE has two CELLS,
  one toward the audience and one toward the back wall; the HIVE tips like a seesaw and only the upward CELL scores a TIP.
  CELL opening centers measured from the visualizer's field image: red (57.5, 58) and (57.5, 84), blue (84.5, 58) and (84.5, 84).
- **FLOWERs** (robots can't touch them at the start): red side at (47, top wall) and (left wall, 47); blue side at (94.5, audience wall) and (right wall, 94.75).
- Start rules (G304): touching the wall, fully on your half, not in the LOADING ZONE, not touching a FLOWER.
  End of AUTO (10.5.4): LEAVE 3 pts = not touching the wall; PARK 5 pts = at least partly in your LOADING ZONE.
- Robot size: **15.5 in wide × 16.5 in long** (`ROBOT_WIDTH` / `ROBOT_LENGTH` in `StartToParkAuto`). A pose against a wall is half the robot's size from it.
- Existing auto: `auto/StartToParkAuto.java` (Driver Station: RED/BLUE Shoot then Park). One OpMode per alliance;
  during INIT the D-pad picks the start (LEFT/RIGHT as the drivers see it, saved in `START_LEFT`):
  - RIGHT: red start (56, 8.25, 90°) against the audience wall → shoot from (56, 26) in the RIGHT SIDE zone,
    facing the RIGHT CELL at about 87° → park (11.75, 106).
  - LEFT: red start (28.5, 133.25, 270°) against the back wall → backs off the wall, then slides to (56, 115.5)
    in the LEFT SIDE zone (clear of the back-wall FLOWER), facing the LEFT CELL at about −87° → park (11.75, 106).
  - Blue = red turned 180°, so blue RIGHT is against the back wall and blue LEFT against the audience wall.
  - Visualizer files: `doc/paths/{red,blue}-{left,right}-start.pp`.
  Flywheels spin up as soon as it starts. At the spot it waits until both wheels are at speed and the heading is
  within `HiveAim.ON_TARGET_DEG` (or `AIM_TIMEOUT_S`), then opens the gate and feeds for `SHOOT_TIME_S`.
  RPM and aim offset come from the shooting zone at the spot, so tuning that zone in TeleOp also tunes the auto shot.
  Configurables: `START_LEFT`, `LEFT_/RIGHT_START_X`, `LEFT_/RIGHT_SHOOT_X/Y`, `LEFT_/RIGHT_PARK_CONTROL_X/Y`,
  `SHOOT` (false = park only), `START_DELAY_S`, `DRIVE_TIMEOUT_S`, `AIM_TIMEOUT_S`, `SHOOT_TIME_S`.
  Gate positions and feed power are `BioBuzzTeleOp.AXON_OPEN/AXON_CLOSED/SHOOT_FEED_POWER`. About 7 s in all.

### Visualizer files (https://visualizer.pedropathing.com)
- File > Open from computer opens `.pp` / `.pp.json` files, which are JSON:
  `{version:"2.0.0", startPoint:{x,y,headingDeg}, lines:[{id,name,color,kind:"atomic", endPoint:{x,y},
  controlPoints:[{x,y}], heading:{type:"constant",degrees} | {type:"linear",startDeg,endDeg} | {type:"tangential",reverse}}],
  sequence:[{kind:"path",lineId}], shapes:[obstacles], robot:{rLength,rWidth,…}}`.
- Saved paths for this project live in `doc/paths/`, with the robot set to 15.5 × 16.5 in (`robot.rWidth` / `rLength`). The visualizer's default is 16 × 16.
- For the other alliance, BIOBUZZ needs a 180° **rotation**, not a left-right mirror. Check what "Duplicate mirrored" does before relying on it.

### Building the Follower — `pedro/Constants.java`
This robot's real setup is in `pedro/Constants.java` and `pedro/Tuning.java` (Mecanum + Pinpoint). The block below is a general example.
Constructor order in the jar is **`new Follower(Localizer, Drivetrain, Algorithm)`**.
Config values are checked when they're *used*, not when they're created. A value that was never set throws
`IllegalStateException: Config variable has not been set`, which doesn't say which value is missing.

```java
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    // Paste the code blocks that AutoTune prints after each tuner here.
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeft");
        c.frontRightName.set("frontRight");
        c.backLeftName.set("backLeft");
        c.backRightName.set("backRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);   // from Mecanum Tuner
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        // optional: c.manualBrakeMode.set(true); c.powerThreshold.set(0.01);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(0.0);      // inches, from Pinpoint Tuner
        c.yPodOffset.set(0.0);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(c -> {
        // Filled in by the Foresight Tuner: forwardTranslational, strafeTranslational,
        // coast, brake, headingFeedback, headingBrakeCoefficients, linear/quadraticBrakeCoefficients,
        // maxAchievableForward/StrafeVelocity, naturalForward/StrafeDeceleration.
    });

    public static Follower create(HardwareMap h) {
        return new Follower(new PinpointLocalizer(h, localizerConfig), new Mecanum(h, drivetrainConfig), new Foresight(foresightConfig));
    }
}
```

Other localizers in `com.pedropathing.revhub.localizers`: `OTOSLocalizer/OTOSConfig`, `OctoQuadLocalizer/OctoQuadConfig`,
`TwoWheelLocalizer/TwoWheelConfig`, `ThreeWheelLocalizer/ThreeWheelConfig`, `ThreeWheelIMULocalizer/ThreeWheelIMUConfig`;
plus `com.pedropathing.localization.FusionLocalizer` (fuse odometry with vision measurements via `addMeasurement(pose, timestampNanos)`).
Drivetrains: `Mecanum`, `Swerve`.

Every config field is a `ConfigVar<T>`: `.set(v)`, `.get()`, `.at(v)` (returns a per-path Modifier). Required fields that are never set throw at construction.

### AutoTune (tuning web page) — `pedro/Tuning.java`
- Open **http://192.168.43.1:10158** on a laptop joined to the Control Hub Wi-Fi (port from `WebServer` in tuning 1.0.3).
- Tuners appear only once they're registered: a **`@Tuner` static method, zero parameters, return type exactly `Procedure`** (rules enforced by `TunerScanner`):

```java
import com.pedropathing.algorithm.Foresight;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.*;

public class Tuning {
    @Tuner public static Procedure mecanum()   { return new MecanumTuner(); }
    @Tuner public static Procedure pinpoint()  { return new PinpointTuner(h -> new Mecanum(h, Constants.drivetrainConfig)); }
    @Tuner public static Procedure foresight() { return new ForesightTuner(h -> new PinpointLocalizer(h, Constants.localizerConfig), h -> new Mecanum(h, Constants.drivetrainConfig)); }
    @Tuner public static Procedure tests()     { return new Tests(h -> new Mecanum(h, Constants.drivetrainConfig), h -> new PinpointLocalizer(h, Constants.localizerConfig), () -> new Foresight(Constants.foresightConfig)); }
}
```
- Order: **Drivetrain (Mecanum Tuner) → Localizer (Pinpoint/OTOS/… Tuner) → Foresight Tuner → Tests** (Line, Curve, Hold, Localization…). Each tuner prints a Java block to paste into `Constants`.

### Follower methods (call `follower.update()` once every loop, always)
| Action | Method |
|---|---|
| Start pose | `setPose(Pose)`, `setX/Y/Heading(double)` |
| Follow a path | `follow(Path)` (there is no `followPath`) |
| Hold a pose | `hold(Pose)`, `hold(Pose, boolean)` |
| Drive manually | `manual(forward, strafe, turn)` or `manual(DrivePowers)` |
| Stop | `stop()` |
| State | `mode()` → `FOLLOW / HOLD / MANUAL / IDLE`; `isBusy()`, `following()`, `holding()`, `idle()` |
| Done checks | `!isBusy()` (settled), `atParametricEnd()` (reached end, looser) |
| Progress | `completion()`, `parametricCompletion()`, `remainingDistance()`, `distanceToEndpoint()`, `pathIndex()`, `currentPath()` |
| Robot state | `pose()`, `velocity()`, `twist()`, `tangentialVelocity()` |
| Debug | `debug()` → `FollowerLog`; `withLogger(Consumer<FollowerLog>)` |
| Finishing behavior | `follower.holdEnd.set(false)` → go IDLE instead of HOLD at path end |

### Paths — `import static com.pedropathing.api.Paths.*;`
```java
Path toScore = line(startPose, scorePose).linear(startPose, scorePose);   // straight line
Path arc     = curve(scorePose, controlPose, parkPose).tangent();          // Bezier; middle poses = control points
Path through = through(a, b, c);                                           // passes through all poses
Path combo   = path(toScore, arc);                                         // chain; outer heading overrides inner
```
Heading interpolation (on any Path): `.tangent()` (default), `.reverseTangent()`, `.constant(rad or Pose)`,
`.linear(startRad, endRad)` / `.linear(startPose, endPose)`, `.facingPoint(Pose or Vector2D)`, or
`.heading(Interpolator.piecewise().until(0.5, Interpolator.tangent).until(1.0, Interpolator.constant(0)))`.
`Interpolator.longLinear(...)` turns the long way around.

Per-path overrides (don't change the global config):
```java
Path slow = line(a, b).constant(0).with(
        Constants.foresightConfig.maxPathSpeed.at(0.6),
        Constants.foresightConfig.maxDecelerationScale.at(0.75));
```
`ForesightConfig.Constraint.NONE` disables an accel/velocity/decel constraint. Full option list: docs "Foresight Options" and "Path Constraints".

### Poses and red/blue mirroring — `com.pedropathing.api.PoseFactory`
```java
PoseFactory blue = PoseFactory.degrees();               // headings in degrees
PoseFactory red  = PoseFactory.degrees().mirrorX(70.75); // x → 141.5 − x, heading → π − heading (checked in bytecode)
Pose start = blue.of(24, 24, 90);                        // stored internally in radians
```
Also `mirrorY`, `mirrorAroundPoint`, `rotateAround`, `mapX/mapY/mapHeading`. `Pose` is immutable:
`withX/withY/withHeading`, `plus/minus/times`, `distance`, `Pose.zero()`.

### TeleOp with Pedro — `com.pedropathing.follower.ManualDrive`
```java
follower.manual(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);           // robot-centric
follower.manual(ManualDrive.fieldCentric(-gamepad1.left_stick_y, gamepad1.left_stick_x,
                                         gamepad1.right_stick_x, follower.pose().heading()));  // field-centric
ManualDrive.driveOrHold(follower, -gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x); // holds when sticks released
DrivePowers locked = ManualDrive.headingLock(follower, Controller.pid(1, 0, 0), powers, targetHeadingRad); // keeps forward/strafe, replaces turn with PID to targetHeading
follower.update();
```
Carry the auto's end pose into TeleOp with a static field (e.g. `OpModeStorage.autonomousEndPose = follower.pose();` in auto `stop()`,
then `follower.setPose(...)` in TeleOp `start()`), or the SDK `blackboard` (sample `ConceptBlackboard`).

### Autonomous template (plain state machine, no Ivy)
```java
@Autonomous(name = "Auto Blue", group = "2. AUTO")
public class AutoBlue extends OpMode {
    private final PoseFactory f = PoseFactory.degrees();
    private final Pose start = f.of(24, 24, 90), score = f.of(48, 48, 90), park = f.of(72, 48, 90);
    private Follower follower;
    private Path toScore, toPark;
    private int state = 0;

    @Override public void init() {
        follower = Constants.create(hardwareMap);
        toScore = Paths.line(start, score).linear(start, score);
        toPark  = Paths.line(score, park).constant(score);
        follower.setPose(start);
        follower.update();
    }
    @Override public void start() { follower.follow(toScore); state = 1; }
    @Override public void loop() {
        follower.update();
        switch (state) {
            case 1: if (!follower.isBusy()) { /* shoot here */ follower.follow(toPark); state = 2; } break;
            case 2: if (!follower.isBusy()) state = 3; break;
        }
        telemetry.addData("state", state);
        telemetry.addData("pose", follower.pose());
        telemetry.update();
    }
}
```
(Template written against the jar API; not yet compiled in this project.)

### Controllers — `com.pedropathing.controllers.Controller`
`Controller.pid(p,i,d)`, `proportional(k)`, `proportionalFeedforward(k)`, `staticFeedforward(k)`,
`piecewise(c).put(threshold, c2)`, `sum(...)`, `.plus/.minus/.times`. `PIDController` has public `kP/kI/kD`.
Useful outside path-following too (e.g. a turret or heading aim).

---

## 5. Panels 1.0.20 — API cheat sheet (checked against the jar)

- Dashboard: **http://192.168.43.1:8001** (Control Hub Wi-Fi). Phone RC: `192.168.49.1:8001`.
- The public docs at ftcontrol.pages.dev show an **older API** (`com.bylazar.ftcontrol.panels.Panels`) that does **not** exist in 1.0.20. Use the names below.

```java
import com.bylazar.configurables.annotations.Configurable;      // + IgnoreConfigurable, Sorter, GenericValue
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.field.PanelsField;
import com.bylazar.field.FieldManager;

// Telemetry to DS + Panels (the project's pattern):
Telemetry tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);
// Or the Panels manager directly:
TelemetryManager pt = PanelsTelemetry.INSTANCE.getTelemetry();
pt.addData("S1 Velocity", rpm);   // numbers can be graphed in the Graph widget
pt.update(telemetry);             // Panels + Driver Station; pt.update() = Panels only

// Field drawing (Pedro coordinates):
FieldManager field = PanelsField.INSTANCE.getField();
field.setOffsets(PanelsField.INSTANCE.getPresets().getPEDRO_PATHING());   // once, in init
field.setStyle("transparent", "blue", 0.75);
field.moveCursor(pose.x(), pose.y());
field.circle(9);
field.moveCursor(pose.x(), pose.y());
field.line(pose.x() + 9 * Math.cos(pose.heading()), pose.y() + 9 * Math.sin(pose.heading()));
field.update();
```
Configurables rules: class annotated `@Configurable`, fields `public static` and **not** `final`
(primitives, String, enums, arrays/lists, nested objects). `@IgnoreConfigurable` hides a field;
`@Sorter(n)` orders them. Don't copy a configurable into a local/constructor arg if you want live edits — read the static field each loop.
Gamepad plugin: `PanelsGamepad.INSTANCE.getFirstManager()` / `getSecondManager()`.

---

## 6. Links

**FTC / FIRST**
- FTC docs home — https://ftc-docs.firstinspires.org/en/latest/index.html
- Android Studio tutorial — https://ftc-docs.firstinspires.org/en/latest/programming_resources/android_studio_java/Android-Studio-Tutorial.html
- SDK Javadoc — https://javadoc.io/doc/org.firstinspires.ftc
- SDK releases / changelog — https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases (also `README.md` in this repo)
- AprilTag clusters (SDK 12 breaking change) — https://ftc-docs.firstinspires.org/apriltag-clusters
- AprilTag / VisionPortal intro — https://ftc-docs.firstinspires.org/en/latest/apriltag/vision_portal/apriltag_intro/apriltag-intro.html
- Color processing — https://ftc-docs.firstinspires.org/en/latest/color_processing/index.html
- Universal IMU — https://ftc-docs.firstinspires.org/en/latest/programming_resources/imu/imu.html
- PIDF coefficients — https://ftc-docs.firstinspires.org/en/latest/programming_resources/shared/pidf_coefficients/pidf-coefficients.html
- Hardware configuration — https://ftc-docs.firstinspires.org/en/latest/hardware_and_software_configuration/configuring/index.html
- Community forum — https://ftc-community.firstinspires.org/

**BIOBUZZ season**
- Competition manual (HTML) — https://ftc.game/cm-html · PDF — https://ftc.game/manual/
- Team updates — https://ftc.game/tu-latest · combined — https://ftc.game/tu-combined
- Season resources — https://www.firstinspires.org/community-blog/biobuzz-kickoff-and-season-resources
- Field resources & CAD — https://ftc-resources.firstinspires.org/ftc/field
- Scoring calculator — https://ftc.game/calculator
- Game summary: alliances collect POLLEN and NECTAR and launch them into their HIVE's CELLS; filling CELLS tips the HIVE;
  at the end NECTAR goes into FLOWERS. 30 s autonomous, 2 min driver-controlled. Check the manual for the rules.

**Pedro Pathing** (docs are for v3; check against this file's jar notes)
- Docs home — https://pedropathing.com/docs/pathing
- What's new in Pedro 3 — https://pedropathing.com/docs/pathing/pedro3
- Constants (Follower setup) — https://pedropathing.com/docs/pathing/tuning/constants
- Tuning (AutoTune) — https://pedropathing.com/docs/pathing/tuning
- Path creation — https://pedropathing.com/docs/pathing/guide/path-creation
- Following / follow states — https://pedropathing.com/docs/pathing/guide/path-following · https://pedropathing.com/docs/pathing/guide/follow-state
- TeleOp usage — https://pedropathing.com/docs/pathing/guide/teleop-usage
- Auto usage (uses Ivy) — https://pedropathing.com/docs/pathing/guide/auto-usage
- Interpolation — https://pedropathing.com/docs/pathing/reference/interpolation
- Coordinates — https://pedropathing.com/docs/pathing/reference/coordinates
- Pose Factory — https://pedropathing.com/docs/pathing/reference/posefactory
- Modifying constants — https://pedropathing.com/docs/pathing/guide/modifiers
- Foresight options / path constraints — https://pedropathing.com/docs/pathing/reference/foresightoptions · https://pedropathing.com/docs/pathing/reference/pathconstraints
- Controllers / logging — https://pedropathing.com/docs/pathing/reference/controllers · https://pedropathing.com/docs/pathing/reference/logging
- Troubleshooting — https://pedropathing.com/docs/pathing/faq
- Source & releases — https://github.com/Pedro-Pathing/PedroPathing/releases · upstream Quickstart https://github.com/Pedro-Pathing/Quickstart

**Panels**
- Docs — https://panels.bylazar.com/docs (older pages: https://ftcontrol.pages.dev/docs/panels/overview — API names outdated)

**Hardware vendors**
- goBILDA Pinpoint — sample `SensorGoBildaPinpoint.java`
- OctoQuad datasheet — https://github.com/DigitalChickenLabs/OctoQuad

---

## 7. Checking a library API yourself

The jars live in the Gradle cache after a sync:

```
~/.gradle/caches/modules-2/files-2.1/com.pedropathing/{core,revhub,tuning}/
~/.gradle/caches/modules-2/files-2.1/com.bylazar/{telemetry,configurables,field,gamepad,…}/
~/.gradle/caches/modules-2/files-2.1/org.firstinspires.ftc/{RobotCore,Hardware,Vision,…}/12.0.0/
```
`revhub`, `tuning` and all Panels modules ship `-sources.jar` files (unzip and read). `core` ships only a
compiled jar: unzip it and run `javap -public -cp <dir> com/pedropathing/follower/Follower.class`.
For `.aar` files, unzip `classes.jar` out of the aar first.

---

## 8. Open items found while building this reference (2026-12-18)

- Pedro is set up for Mecanum + Pinpoint (two pods) but **not tuned yet**. Run AutoTune 1 → 4 and paste each printed block into `pedro/Constants.java`.
  Until then, `Constants.create()` throws "Config variable has not been set".
- The drive directions in `Constants.drivetrainConfig` were inferred from the TeleOp. Confirm them with the Mecanum procedure.
- `TeamCode/.../teamcode/readme.md` has an uncommitted change: an old copy of the TeleOp pasted into the SDK readme.
