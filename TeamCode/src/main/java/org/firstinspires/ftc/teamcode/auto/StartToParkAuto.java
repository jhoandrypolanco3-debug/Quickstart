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
 * Two start positions, picked with the D-pad during INIT (LEFT and RIGHT as the drivers see the field
 * from their station, the same as the LEFT/RIGHT CELL and the LEFT/RIGHT SIDE shooting zones):
 *   RIGHT  red: back against the AUDIENCE wall, 56 in from the red wall. Shoots from the RIGHT SIDE zone.
 *   LEFT   red: back against the BACK wall, 28.5 in from the red wall. Shoots from the LEFT SIDE zone.
 *          It leaves the wall straight first, then slides over, so it stays clear of the FLOWER at (47, back wall).
 * Blue is the same turned 180 degrees, so blue RIGHT is against the back wall and blue LEFT against the audience wall.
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
 * Same paths in the visualizer (https://visualizer.pedropathing.com): File > Open from computer >
 * doc/paths/{red,blue}-{left,right}-start.pp.
 */
@Configurable
public abstract class StartToParkAuto extends OpMode {

    // Our robot, in inches. Length runs front to back, width side to side.
    public static double ROBOT_LENGTH = 16.5;
    public static double ROBOT_WIDTH = 15.5;

    // Start position. The D-pad changes it during INIT; TeleOp's BACK reset uses the last one picked.
    public static boolean START_LEFT = false; // false = RIGHT start, true = LEFT start

    // RIGHT start (red: back against the audience wall, facing the HIVE). All x/y are red coordinates.
    public static double RIGHT_START_X = 56;         // robot center, in from the red wall (red half ends at 70.75)
    public static double RIGHT_SHOOT_X = 56;         // in the RIGHT SIDE zone, about 32 in below the RIGHT CELL
    public static double RIGHT_SHOOT_Y = 26;
    public static double RIGHT_PARK_CONTROL_X = 20;  // bends the park path toward our wall, clear of the HIVE
    public static double RIGHT_PARK_CONTROL_Y = 40;

    // LEFT start (red: back against the back wall, facing the HIVE).
    public static double LEFT_START_X = 28.5;        // FLOWER at x 43.4..50.1 on the back wall; the robot spans x 20.75..36.25
    public static double LEFT_SHOOT_X = 56;          // in the LEFT SIDE zone, about 32 in above the LEFT CELL
    public static double LEFT_SHOOT_Y = 115.5;
    public static double LEFT_PARK_CONTROL_X = 20;
    public static double LEFT_PARK_CONTROL_Y = 101.5;

    // Shooting. The spot must be inside a ShootingZones zone to use that zone's RPM;
    // outside every zone the ShooterConstants defaults are used.
    public static boolean SHOOT = true;       // false = skip shooting, just park
    public static double START_DELAY_S = 0;   // wait after START before moving
    public static double DRIVE_TIMEOUT_S = 4; // go on to aiming even if the path hasn't settled by then
    public static double AIM_TIMEOUT_S = 2;   // shoot anyway if the wheels or heading aren't ready by then
    public static double SHOOT_TIME_S = 3;    // gate open + feed this long; long enough for every preload

    public static double PARK_WALL_GAP = 4;   // inches between the robot's side and the wall (LEAVE needs no wall contact)
    public static double PARK_Y = 106;        // middle of the LOADING ZONE (y 94.5..117.6)
    // Park x = gap + half the robot's width: the robot spans x 4..19.5, the LOADING ZONE is x 0..11.4.

    public static final double FIELD_SIZE = 141.5;
    public static final double FIELD_CENTER = FIELD_SIZE / 2;

    private enum State { WAITING, START_DELAY, DRIVE_TO_SHOOT, AIMING, SHOOTING, DRIVE_TO_PARK, PARKED }

    private Follower follower;
    private Shooter shooter;
    private Pose start, shootPose, park, cell;
    private Path toShoot, shootToPark, startToPark;
    private ShootingZones.Zone zone;           // zone at the shooting spot, null = none
    private double s1Rpm, s2Rpm, zoneOffsetDeg;
    private boolean planLeft;                  // START_LEFT the current plan was built for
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
        PoseStorage.red = isRed();
    }

    /**
     * Poses, shot speeds and paths for START_LEFT, and sets the follower to the start pose.
     * Runs again when the start changes during INIT and at START, so Panels changes made during INIT are used.
     */
    private void buildPlan() {
        boolean red = isRed();
        boolean left = START_LEFT;
        PoseFactory poses = alliancePoses(red);
        double heading = startHeadingDeg(left);

        start = startPose(red);
        double shootX = left ? LEFT_SHOOT_X : RIGHT_SHOOT_X;
        double shootY = left ? LEFT_SHOOT_Y : RIGHT_SHOOT_Y;
        Pose parkControl = left
                ? poses.of(LEFT_PARK_CONTROL_X, LEFT_PARK_CONTROL_Y, heading)
                : poses.of(RIGHT_PARK_CONTROL_X, RIGHT_PARK_CONTROL_Y, heading);
        park = poses.of(PARK_WALL_GAP + ROBOT_WIDTH / 2, PARK_Y, heading);

        // Shooting spot, aimed with the TeleOp code so the zone's RPM and aim offsets apply here too.
        Pose spot = poses.of(shootX, shootY, heading);
        zone = ShootingZones.find(spot, red, null);
        zoneOffsetDeg = zone != null ? zone.aimOffsetDeg : 0.0;
        s1Rpm = zone != null ? zone.s1Rpm : ShooterConstants.S1_TARGET_RPM;
        s2Rpm = zone != null ? zone.s2Rpm : ShooterConstants.S2_TARGET_RPM;
        cell = HiveAim.target(red, HiveAim.leftCell(spot, red, false));
        shootPose = spot.withHeading(HiveAim.headingTo(spot, cell, zoneOffsetDeg));

        // To the spot, turning to the CELL on the way. LEFT first backs straight off the wall (control point
        // level with the spot, right below the start) so the robot's corner stays clear of the FLOWER.
        toShoot = left
                ? Paths.curve(start, poses.of(LEFT_START_X, shootY, heading), shootPose).linear(start, shootPose)
                : Paths.line(start, shootPose).linear(start, shootPose);
        // One curve to the park, pulled toward our wall by the control point to stay clear of the HIVE.
        shootToPark = Paths.curve(shootPose, parkControl, park).linear(shootPose, park);
        startToPark = Paths.curve(start, parkControl, park).constant(start);

        planLeft = left;
        follower.setPose(start);
        follower.update();
    }

    /** Where the robot starts AUTO (START_LEFT picks the position). TeleOp also uses it to reset the Pinpoint pose. */
    public static Pose startPose(boolean red) {
        boolean left = START_LEFT;
        // Back against the wall: half the robot's length from it.
        double y = left ? FIELD_SIZE - ROBOT_LENGTH / 2 : ROBOT_LENGTH / 2;
        return alliancePoses(red).of(left ? LEFT_START_X : RIGHT_START_X, y, startHeadingDeg(left));
    }

    /** Red start heading: facing the HIVE, away from the wall the robot's back is against. */
    private static double startHeadingDeg(boolean left) {
        return left ? 270 : 90;
    }

    /** Red uses the numbers as written; blue turns them 180 degrees around the field center. */
    private static PoseFactory alliancePoses(boolean red) {
        return red
                ? PoseFactory.degrees()
                : PoseFactory.degrees().rotateAround(FIELD_CENTER, FIELD_CENTER, 180);
    }

    @Override
    public void init_loop() {
        if (gamepad1.dpad_left || gamepad2.dpad_left) START_LEFT = true;
        if (gamepad1.dpad_right || gamepad2.dpad_right) START_LEFT = false;
        if (START_LEFT != planLeft) buildPlan(); // D-pad or Panels changed the start

        boolean red = isRed();
        boolean left = planLeft;
        // Red RIGHT and blue LEFT start against the audience wall; the other two against the back wall.
        String wall = red != left ? "AUDIENCE wall" : "BACK wall (far from the audience)";
        tele.addLine("D-pad LEFT / RIGHT = start position, as the drivers see it");
        tele.addLine(String.format(Locale.US, "%s %s start: back against the %s",
                red ? "RED" : "BLUE", left ? "LEFT" : "RIGHT", wall));
        tele.addData("Robot center", "%.1f in from our alliance wall", left ? LEFT_START_X : RIGHT_START_X);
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
        buildPlan(); // also sets the pose again in case the robot was nudged during init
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

        tele.addData("Start", planLeft ? "LEFT" : "RIGHT");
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
