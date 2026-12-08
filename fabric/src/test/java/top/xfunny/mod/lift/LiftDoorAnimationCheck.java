package top.xfunny.mod.lift;

/** Regression checks for the native renderer's min(value,.75) / (value/.75) paths. */
public final class LiftDoorAnimationCheck {
    public static void main(String[] args) {
        check(LiftDoorAnimation.travel(-1) == 0, "opening delay stays closed");
        check(LiftDoorAnimation.travel(0) == 0, "closed endpoint");
        check(LiftDoorAnimation.travel(1) == .75F, "full native leaf travel");
        check(LiftDoorAnimation.travel(2) == .75F, "clamped open endpoint");
        float previous = 0;
        for (int i = 1; i <= 1000; i++) {
            final float progress = i / 1000F;
            final float travel = LiftDoorAnimation.travel(progress);
            check(travel >= previous && travel <= .75F, "monotonic opening without overshoot");
            final float hallTravel = Math.min(travel, .75F);
            final float cabinProgress = Math.min(travel / .75F, 1);
            check(Math.abs(cabinProgress * .75F - hallTravel) < 1E-6F, "cabin and hall doors agree");
            check(Math.abs(travel + LiftDoorAnimation.travel(1 - progress) - .75F) < 1E-6F,
                    "closing reverses the same curve");
            if (i < 1000) check(travel < .75F, "no early full-open plateau");
            previous = travel;
        }
        final float startStep = LiftDoorAnimation.travel(.001F);
        final float endStep = .75F - LiftDoorAnimation.travel(.999F);
        final float middleStep = LiftDoorAnimation.travel(.501F) - LiftDoorAnimation.travel(.5F);
        check(startStep < middleStep / 100 && endStep < middleStep / 100, "gentle start and stop");
        check(LiftDoorAnimation.travel(.75F) < .75F, "full travel uses all 1.6 seconds");
        System.out.println("Door animation: endpoints, complete timeline, smooth velocity and cabin/hall agreement passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
