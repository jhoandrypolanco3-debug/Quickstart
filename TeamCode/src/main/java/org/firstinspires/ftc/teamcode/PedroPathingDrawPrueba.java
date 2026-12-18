package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class PedroPathingDrawPrueba {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose point1 = poseFactory.of(55.8179, 32.6986, 180);
    private final Pose point2 = poseFactory.of(76.0489, 33.5861, -177.4882);
    private final Pose point3Start = poseFactory.of(76.0489, 33.5861, 0);
    private final Pose point3 = poseFactory.of(95.2169, 33.904, 0);
    private final Pose point4 = poseFactory.of(95.5563, 2.8208, 90.6256);
    private final Pose point5 = poseFactory.of(119.3574, 2.9665, -179.6493);
    private final Pose point6 = poseFactory.of(119.2056, 24.0478, -89.5874);
    private final Pose point7 = poseFactory.of(119.0856, 42.8439, -89.6342);
    private final Pose point8 = poseFactory.of(45.8558, 47.0714, -3.304);
    private final Pose point9 = poseFactory.of(20.9045, 47.4607, -0.8937);
    private final Pose point10 = poseFactory.of(21.7791, 0, 91.0557);
    private final Pose point11 = poseFactory.of(0, 0.5981, -1.573);
    private final Pose point12 = poseFactory.of(11.4703, 70.2913, -99.3461);
    private final Pose point13 = poseFactory.of(12.7602, 120.4591, -91.4728);
    private final Pose point14 = poseFactory.of(95.3082, 118.9099, 178.9248);
    private final Pose point15 = poseFactory.of(96.345, 129.2052, -95.7509);
    private final Pose point16 = poseFactory.of(69.3081, 129.2619, -0.1202);
    private final Pose point17 = poseFactory.of(45.4575, 129.8175, -1.3344);
    private final Pose point18 = poseFactory.of(3.9275, 129.8225, -0.007);
    private final Pose point19 = poseFactory.of(2.1333, 104.1826, 85.9973);

    public Path path1() {
        return Paths.line(start, point1).constant(point1);
    }

    public Path path2() {
        return Paths.line(point1, point2).reverseTangent();
    }

    public Path path3() {
        return Paths.line(point3Start, point3).linear(point3Start, point3);
    }

    public Path path4() {
        return Paths.line(point3, point4).reverseTangent();
    }

    public Path path5() {
        return Paths.line(point4, point5).reverseTangent();
    }

    public Path path6() {
        return Paths.line(point5, point6).reverseTangent();
    }

    public Path path7() {
        return Paths.line(point6, point7).reverseTangent();
    }

    public Path path8() {
        return Paths.line(point7, point8).reverseTangent();
    }

    public Path path9() {
        return Paths.line(point8, point9).reverseTangent();
    }

    public Path path10() {
        return Paths.line(point9, point10).reverseTangent();
    }

    public Path path11() {
        return Paths.line(point10, point11).reverseTangent();
    }

    public Path path12() {
        return Paths.line(point11, point12).reverseTangent();
    }

    public Path path13() {
        return Paths.line(point12, point13).reverseTangent();
    }

    public Path path14() {
        return Paths.line(point13, point14).reverseTangent();
    }

    public Path path15() {
        return Paths.line(point14, point15).reverseTangent();
    }

    public Path path16() {
        return Paths.line(point15, point16).reverseTangent();
    }

    public Path path17() {
        return Paths.line(point16, point17).reverseTangent();
    }

    public Path path18() {
        return Paths.line(point17, point18).reverseTangent();
    }

    public Path path19() {
        return Paths.line(point18, point19).reverseTangent();
    }
}
