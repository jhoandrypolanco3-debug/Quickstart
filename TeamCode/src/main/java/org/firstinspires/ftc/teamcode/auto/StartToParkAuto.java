package org.firstinspires.ftc.teamcode.auto;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.JoinedTelemetry;
import com.bylazar.telemetry.PanelsTelemetry;
import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.HiveAim;
import org.firstinspires.ftc.teamcode.PoseStorage;
import org.firstinspires.ftc.teamcode.Shooter;
import org.firstinspires.ftc.teamcode.ShooterConstants;
import org.firstinspires.ftc.teamcode.ShootingZones;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Locale;

/**
 * BIOBUZZ autonomous: shoot the preloads into our HIVE, then park in our LOADING ZONE.
 *
 * Steps:
 *   1. START_DELAY  wait START_DELAY_S (0 = go at once; more lets a partner robot go first).
 *   2. DRIVE_TO_SHOOT  flywheels spin up while the robot drives to the shooting spot and turns to the CELL.
 *   3. AIMING  wait until both flywheels are at speed and the heading is on target (or AIM_TIMEOUT_S runs out).
 *   4. SHOOTING  gate open + feed for SHOOT_TIME_S (same as holding LB in TeleOp).
 *   5. DRIVE_TO_PARK  shooter off, curve to the LOADING ZONE.
 *   6. PARKED  the follower keeps holding the park pose.
 * SHOOT = false skips 2 to 4 and drives straight from the start to the park.
 *
 * Aim and speed use the TeleOp code: HiveAim picks the CELL on the robot's side of the HIVE and the heading
 * (with AIM_OFFSET_DEG and SHOOTER_FACING_DEG), and the ShootingZones zone at the shooting spot sets the RPM
 * and its extra aim offset. So tuning a zone in TeleOp also tunes this shot.
 *
 * Scoring at the end of AUTO (Competition Manual 10.5.4):
 *   LEAVE 3 pts = robot no longer touching the perimeter wall.
 *   PARK  5 pts = robot at least partially in its own ALLIANCE'S LOADING ZONE.
 * The park pose keeps the robot half in the LOADING ZONE but 4 in off the wall, so it earns both.
 *
 * Start rules (G304): touching the perimeter wall, fully on our alliance's half of the field
 * (red = left half from the audience, blue = right half), not in the LOADING ZONE, not touching a FLOWER.
 *
 * Coordinates are Pedro's: inches, origin in the corner where the audience wall meets the red alliance wall,
 * +x toward blue, +y away from the audience, heading 0 = facing blue, counter-clockwise positive.
 * The numbers below are for RED. Blue uses the same numbers turned 180 degrees around the field center
 * (the BIOBUZZ field is rotationally symmetric), so both autos follow the same shape of path.
 *
 * Same path in the visualizer (https://visualizer.pedropathing.com): File > Open from computer >
 * doc/paths/red-start-to-park.pp or doc/paths/blue-start-to-park.pp.
 */
@Configurable
public abstract class StartToParkAuto extends OpMode {

    // Our robot, in inches. Length runs front to back, width side to side.
    public static double ROBOT_LENGTH = 16.5;
    public static double ROBOT_WIDTH = 15.5;

    public static double START_X = 56;        // center of the robot, in our half (red half ends at 70.75)
    public static double START_HEADING = 90;  // degrees: facing away from the audience wall

    // Shooting (red coordinates). The spot must be inside a ShootingZones zone to use that zone's RPM;
    // outside every zone the ShooterConstants defaults are used.
    public static boolean SHOOT = true;       // false = skip shooting, just park
    public static double SHOOT_X = 56;        // in the RIGHT SIDE zone, about 32 in below the red HIVE's RIGHT CELL
    public static double SHOOT_Y = 26;
    public static double START_DELAY_S = 0;   // wait after START before moving
    public static double DRIVE_TIMEOUT_S = 4; // go on to aiming even if the path hasn't settled by then
    public static double AIM_TIMEOUT_S = 2;   // shoot anyway if the wheels or heading aren't ready by then
    public static double SHOOT_TIME_S = 3;    // gate open + feed this long; long enough for every preload

    public static double CONTROL_X = 20;      // bends the park path toward our wall so it stays clear of the HIVE
    public static double CONTROL_Y = 40;

    public static double PARK_WALL_GAP = 4;   // inches between the robot's side and the wall (LEAVE needs no wall contact)
    public static double PARK_Y = 106;        // middle of the LOADING ZONE (y 94.5..117.6)
    // Park x = gap + half the robot's width: the robot spans x 4..19.5, the LOADING ZONE is x 0..11.4.

    public static final double FIELD_CENTER = 141.5 / 2;

    private enum State { WAITING, START_DELAY, DRIVE_TO_SHOOT, AIMING, SHOOTING, DRIVE_TO_PARK, PARKED }

    private Follower follower;
    private Shooter shooter;
    private Pose start, shootPose, park, cell;
    private Path toShoot, shootToPark, startToPark;
    private ShootingZones.Zone zone;           // zone at the shooting spot, null = none
    private double s1Rpm, s2Rpm, zoneOffsetDeg;
    private State state = State.WAITING;
    private final ElapsedTime stateTimer = new ElapsedTime();
    private Telemetry tele;

    /** true for the red OpMode, false for blue. */
    protected abstract boolean isRed();

    @Override
    public void init() {
        tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

        shooter = new Shooter(hardwareMap);
        shooter.feed(false); // gate closed so the preloads stay in

        follower = Constants.create(hardwareMap);
        buildPlan();
        follower.setPose(start);
        follower.update();
        PoseStorage.red = isRed();
    }

    /** Poses, shot speeds and paths. Runs again at START, so Panels changes made during INIT are used. */
    private void buildPlan() {
        boolean red = isRed();
        PoseFactory poses = alliancePoses(red);

        start = startPose(red);
        Pose control = poses.of(CONTROL_X, CONTROL_Y, START_HEADING);
        park = poses.of(PARK_WALL_GAP + ROBOT_WIDTH / 2, PARK_Y, START_HEADING);

        // Shooting spot, aimed with the TeleOp code so the zone's RPM and aim offsets apply here too.
        Pose spot = poses.of(SHOOT_X, SHOOT_Y, START_HEADING);
        zone = ShootingZones.find(spot, red, null);
        zoneOffsetDeg = zone != null ? zone.aimOffsetDeg : 0.0;
        s1Rpm = zone != null ? zone.s1Rpm : ShooterConstants.S1_TARGET_RPM;
        s2Rpm = zone != null ? zone.s2Rpm : ShooterConstants.S2_TARGET_RPM;
        cell = HiveAim.target(red, HiveAim.leftCell(spot, red, false));
        shootPose = spot.withHeading(HiveAim.headingTo(spot, cell, zoneOffsetDeg));

        // Straight to the spot, turning to the CELL on the way.
        toShoot = Paths.line(start, shootPose).linear(start, shootPose);
        // One curve to the park, pulled toward our wall by the control point to stay clear of the HIVE.
        shootToPark = Paths.curve(shootPose, control, park).linear(shootPose, park);
        startToPark = Paths.curve(start, control, park).constant(start);
    }

    /** Where the robot starts AUTO. TeleOp also uses it to reset the Pinpoint pose. */
    public static Pose startPose(boolean red) {
        // Start y = half the robot's length, so its back touches the audience wall.
        return alliancePoses(red).of(START_X, ROBOT_LENGTH / 2, START_HEADING);
    }

    /** Red uses the numbers as written; blue turns them 180 degrees around the field center. */
    private static PoseFactory alliancePoses(boolean red) {
        return red
                ? PoseFactory.degrees()
                : PoseFactory.degrees().rotateAround(FIELD_CENTER, FIELD_CENTER, 180);
    }

    @Override
    public void init_loop() {
        tele.addLine(isRed() ? "RED: back against the AUDIENCE wall" : "BLUE: back against the wall FACING the audience");
        tele.addData("Robot center", "%.1f in from our alliance's side wall", START_X);
        tele.addData("Start pose", poseText(start));
        if (SHOOT) {
            tele.addData("Shoot from", "%s  (%s)", poseText(shootPose), zone != null ? zone.name : "no zone: default RPM");
            tele.addData("Shot RPM", "S1 %.0f  S2 %.0f", s1Rpm, s2Rpm);
        } else {
            tele.addLine("SHOOT is off: park only");
        }
        tele.addData("Devices", shooter.devices());
        tele.update();
    }

    @Override
    public void start() {
        buildPlan();
        follower.setPose(start); // set again in case the robot was nudged during init
        follower.update();
        setState(State.START_DELAY);
    }

    @Override
    public void loop() {
        follower.update(); // must run every loop
        Pose pose = follower.pose();
        PoseStorage.pose = pose; // TeleOp starts its Pinpoint pose from here
        double aimError = HiveAim.error(pose, cell, zoneOffsetDeg);

        switch (state) {
            case START_DELAY:
                if (stateTimer.seconds() >= START_DELAY_S) {
                    if (SHOOT) {
                        shooter.spinUp(s1Rpm, s2Rpm); // spin up while driving
                        follower.follow(toShoot);
                        setState(State.DRIVE_TO_SHOOT);
                    } else {
                        follower.follow(startToPark);
                        setState(State.DRIVE_TO_PARK);
                    }
                }
                break;
            case DRIVE_TO_SHOOT:
                // The follower keeps holding the shooting pose after the path ends.
                if (!follower.isBusy() || stateTimer.seconds() >= DRIVE_TIMEOUT_S) setState(State.AIMING);
                break;
            case AIMING:
                if ((shooter.ready() && HiveAim.onTarget(aimError)) || stateTimer.seconds() >= AIM_TIMEOUT_S) {
                    shooter.feed(true);
                    setState(State.SHOOTING);
                }
                break;
            case SHOOTING:
                if (stateTimer.seconds() >= SHOOT_TIME_S) {
                    shooter.stop();
                    follower.follow(shootToPark);
                    setState(State.DRIVE_TO_PARK);
                }
                break;
            case DRIVE_TO_PARK:
                if (!follower.isBusy()) setState(State.PARKED); // the follower keeps holding the park pose
                break;
            default:
                break;
        }

        tele.addData("State", "%s  %.1f s", state, stateTimer.seconds());
        tele.addData("Pose", poseText(pose));
        tele.addData("Aim", "error %.1f deg  %s", Math.toDegrees(aimError), HiveAim.onTarget(aimError) ? "ON TARGET" : "");
        tele.addData("Shooter", "S1 %.0f / %.0f  S2 %.0f / %.0f  %s",
                shooter.s1Rpm(), shooter.s1Goal(), shooter.s2Rpm(), shooter.s2Goal(), shooter.ready() ? "READY" : "");
        tele.addData("Path done", "%.0f%%", follower.completion() * 100);
        tele.update();
    }

    @Override
    public void stop() {
        shooter.stop();
    }

    private void setState(State next) {
        state = next;
        stateTimer.reset();
    }

    private static String poseText(Pose p) {
        return String.format(Locale.US, "x %.1f  y %.1f  heading %.0f deg", p.x(), p.y(), Math.toDegrees(p.heading()));
    }
}
