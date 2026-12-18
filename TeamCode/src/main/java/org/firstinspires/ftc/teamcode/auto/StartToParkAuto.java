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

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.PoseStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Locale;

/**
 * BIOBUZZ autonomous: drive from the starting spot into our LOADING ZONE.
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

    public static double CONTROL_X = 20;      // bends the path toward our wall so it stays clear of the HIVE
    public static double CONTROL_Y = 40;

    public static double PARK_WALL_GAP = 4;   // inches between the robot's side and the wall (LEAVE needs no wall contact)
    public static double PARK_Y = 106;        // middle of the LOADING ZONE (y 94.5..117.6)
    // Park x = gap + half the robot's width: the robot spans x 4..19.5, the LOADING ZONE is x 0..11.4.

    public static final double FIELD_CENTER = 141.5 / 2;

    private enum State { WAITING, DRIVING, PARKED }

    private Follower follower;
    private Pose start;
    private Path toPark;
    private State state = State.WAITING;
    private Telemetry tele;

    /** true for the red OpMode, false for blue. */
    protected abstract boolean isRed();

    @Override
    public void init() {
        tele = new JoinedTelemetry(PanelsTelemetry.INSTANCE.getFtcTelemetry(), telemetry);

        PoseFactory poses = alliancePoses(isRed());
        double parkX = PARK_WALL_GAP + ROBOT_WIDTH / 2;

        start = startPose(isRed());
        Pose control = poses.of(CONTROL_X, CONTROL_Y, START_HEADING);
        Pose park = poses.of(parkX, PARK_Y, START_HEADING);

        // One curve: start -> (pulled toward the control point) -> park, keeping the start heading.
        toPark = Paths.curve(start, control, park).constant(start);

        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();
        PoseStorage.red = isRed();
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
        tele.update();
    }

    @Override
    public void start() {
        follower.setPose(start); // set again in case the robot was nudged during init
        follower.update();
        follower.follow(toPark);
        state = State.DRIVING;
    }

    @Override
    public void loop() {
        follower.update(); // must run every loop
        PoseStorage.pose = follower.pose(); // TeleOp starts its Pinpoint pose from here

        if (state == State.DRIVING && !follower.isBusy()) {
            state = State.PARKED; // the follower keeps holding the park pose
        }

        tele.addData("State", state);
        tele.addData("Pose", poseText(follower.pose()));
        tele.addData("Path done", "%.0f%%", follower.completion() * 100);
        tele.update();
    }

    private static String poseText(Pose p) {
        return String.format(Locale.US, "x %.1f  y %.1f  heading %.0f deg", p.x(), p.y(), Math.toDegrees(p.heading()));
    }
}
