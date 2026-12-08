package top.xfunny.mod.lift;

import java.util.function.IntToLongFunction;

/** The floor shown by the indicator during travel, independent of the car's real position. */
public final class LiftFloorPreview {
    private static final double TARGET_REVEAL_LEAD_MILLIS = 1000;
    private static final double FINAL_SEQUENCE_LEAD_MILLIS = 2000;
    private static final double CRUISE_CATCH_UP_RATE = 2;
    private static final double CRUISE_PAUSE_MILLIS = 1000;
    private static final long RETARGET_FLOOR_DISPLAY_MILLIS = 100;

    private int targetFloor = -1;
    private int direction;
    private int displayedFloor = -1;
    private int retargetStartFloor = -1;
    private long retargetElapsedMillis;
    private long nextRetargetFlipMillis;
    private long lastSyncedFlipNanos = Long.MIN_VALUE;
    private int finalSequenceFloor;
    private double catchUpLead;
    private double initialSpeed;
    private double peakSpeed;
    private double runStart;
    private double accelerationMillis;
    private double accelerationEnd;
    private double catchUpMillis;
    private double cruiseCatchUpEnd;
    private double cruiseResume;
    private double targetRevealMillis;
    private double finalSequenceStartMillis;
    private double finalSequenceStart;
    private boolean showingTarget;

    public int getDisplayedFloor() {
        return displayedFloor;
    }

    public void applySyncedFloor(int floor, boolean retargeting, long nowNanos) {
        targetFloor = -1;
        if (floor == displayedFloor) {
            return;
        }
        if (!retargeting || floor < 0 || displayedFloor < 0) {
            displayedFloor = floor;
        } else if (lastSyncedFlipNanos == Long.MIN_VALUE
                || nowNanos - lastSyncedFlipNanos >= RETARGET_FLOOR_DISPLAY_MILLIS * 1_000_000) {
            // A snapshot can arrive after several server flips. Show each floor locally.
            displayedFloor += Integer.compare(floor, displayedFloor);
        } else {
            return;
        }
        lastSyncedFlipNanos = nowNanos;
    }

    public boolean isRetargeting() {
        return targetFloor >= 0 && retargetStartFloor >= 0;
    }

    public int getRevealedTarget() {
        return showingTarget ? targetFloor : -1;
    }

    public void applyCommittedTarget(int committedFloor) {
        if (targetFloor < 0) {
            return;
        }
        if (committedFloor == targetFloor) {
            showingTarget = true;
            displayedFloor = targetFloor;
        } else if (displayedFloor == targetFloor) {
            displayedFloor = beforeTarget(targetFloor);
        }
    }

    public void reset() {
        targetFloor = -1;
        displayedFloor = -1;
    }

    public void update(int target, int floorCount, IntToLongFunction floorProgress, double previousProgress,
            double progress, double previousSpeed, double speed, double predictedPeakSpeed,
            double predictedBrakingDistance, double acceleration, boolean brakingNow, long millisElapsed) {
        if (speed == 0 || target < 0 || target >= floorCount) {
            reset();
            return;
        }

        final int travelDirection = speed > 0 ? 1 : -1;
        final double targetProgress = floorProgress.applyAsLong(target);
        if ((targetProgress - progress) * travelDirection <= 0) {
            reset();
            return;
        }

        if (targetFloor != target || direction != travelDirection || displayedFloor >= floorCount) {
            planRun(target, travelDirection, floorCount, floorProgress, targetProgress, previousProgress,
                    previousSpeed, predictedPeakSpeed, predictedBrakingDistance, acceleration);
            if (previousSpeed == 0) {
                return;
            }
        }

        if (retargetStartFloor >= 0 && !showingTarget) {
            advanceRetarget(millisElapsed);
            return;
        }

        final double runProgress = direction * progress;
        final double runElapsed = showingTarget ? 0 : elapsedAt(runProgress, acceleration);
        if (showingTarget || brakingNow || runElapsed + 1E-6 >= targetRevealMillis) {
            showingTarget = true;
            displayedFloor = target;
            return;
        }

        final int indicatedFloor;
        if (runElapsed + 1E-6 >= finalSequenceStartMillis) {
            final double sequenceProgress = fractionComplete(runElapsed - finalSequenceStartMillis,
                    targetRevealMillis - finalSequenceStartMillis);
            indicatedFloor = stepBetween(finalSequenceFloor, target, sequenceProgress);
        } else {
            final double cruiseProgress = cruiseDisplayProgress(runProgress);
            final double catchUp = fractionComplete(runElapsed, catchUpMillis);
            // The next floor is already shown at departure. Give it a full interval before the first scheduled flip.
            final double lead = 0.5 + (catchUpLead - 0.5) * acceleratingFraction(catchUp);
            indicatedFloor = (int) Math.round(floorCoordinate(direction * cruiseProgress, floorCount, floorProgress)
                    + direction * lead);
        }

        final int travelFloor = beforeTarget(indicatedFloor);
        displayedFloor = direction > 0 ? Math.max(displayedFloor, travelFloor) : Math.min(displayedFloor, travelFloor);
    }

    private void advanceRetarget(long millisElapsed) {
        retargetElapsedMillis += millisElapsed;
        if (retargetElapsedMillis < nextRetargetFlipMillis) {
            return;
        }

        final int floorsToTarget = Math.abs(targetFloor - retargetStartFloor);
        final int nextStep = Math.abs(displayedFloor - retargetStartFloor) + 1;
        // Reserve one visible interval per floor, then ease through any time left before reveal.
        final double flexibleMillis = targetRevealMillis - floorsToTarget * RETARGET_FLOOR_DISPLAY_MILLIS;
        final double progress = fractionComplete(retargetElapsedMillis - nextStep * RETARGET_FLOOR_DISPLAY_MILLIS,
                flexibleMillis);
        if (acceleratingFraction(progress) + 1E-9 >= (double) nextStep / floorsToTarget) {
            displayedFloor += direction;
            nextRetargetFlipMillis = retargetElapsedMillis + RETARGET_FLOOR_DISPLAY_MILLIS;
            showingTarget = displayedFloor == targetFloor;
        }
    }

    private void planRun(int target, int travelDirection, int floorCount, IntToLongFunction floorProgress,
            double targetProgress, double previousProgress, double previousSpeed, double predictedPeakSpeed,
            double predictedBrakingDistance, double acceleration) {
        final boolean continuingRun = targetFloor >= 0 && previousSpeed * travelDirection > 0
                && direction == travelDirection && displayedFloor >= 0 && displayedFloor < floorCount
                && (target - displayedFloor) * travelDirection >= 0;
        retargetStartFloor = continuingRun ? displayedFloor : -1;
        retargetElapsedMillis = 0;
        nextRetargetFlipMillis = RETARGET_FLOOR_DISPLAY_MILLIS;
        targetFloor = target;
        direction = travelDirection;
        initialSpeed = Math.abs(previousSpeed);
        peakSpeed = predictedPeakSpeed;
        if (!continuingRun) {
            final int currentFloor = (int) Math.round(floorCoordinate(previousProgress, floorCount, floorProgress));
            final boolean departingFromFloor = previousSpeed == 0
                    && Math.abs(previousProgress - floorProgress.applyAsLong(currentFloor)) < 1E-6;
            displayedFloor = departingFromFloor ? currentFloor + direction : beforeTarget(currentFloor);
        }
        showingTarget = displayedFloor == target;
        if (showingTarget) {
            return;
        }

        runStart = direction * previousProgress;
        final double brakingStart = Math.max(runStart, direction * targetProgress - predictedBrakingDistance);
        accelerationMillis = Math.max(0, (peakSpeed - initialSpeed) / acceleration);
        accelerationEnd = runStart + accelerationMillis * (initialSpeed + peakSpeed) / 2;

        final double cruiseMillis = Math.max(0, (brakingStart - accelerationEnd) / peakSpeed);
        final double brakingMillis = accelerationMillis + cruiseMillis;
        // Leave time to advance the display when a late call changes the target.
        final double revealLeadMillis = continuingRun
                ? Math.min(TARGET_REVEAL_LEAD_MILLIS, brakingMillis / 2) : TARGET_REVEAL_LEAD_MILLIS;
        targetRevealMillis = Math.max(0, brakingMillis - revealLeadMillis);
        if (continuingRun) {
            return;
        }
        if (cruiseMillis <= FINAL_SEQUENCE_LEAD_MILLIS) {
            // Use the same position-based ramp all the way to the reveal if there is no room for a separate tail.
            catchUpMillis = targetRevealMillis;
            final double acceleratingMillis = Math.min(targetRevealMillis, accelerationMillis);
            cruiseCatchUpEnd = runStart + acceleratingMillis * (initialSpeed + acceleration * acceleratingMillis / 2)
                    + (targetRevealMillis - acceleratingMillis) * peakSpeed;
            cruiseResume = cruiseCatchUpEnd;
            finalSequenceStartMillis = targetRevealMillis;
            final double floorAtReveal = floorCoordinate(direction * cruiseCatchUpEnd, floorCount, floorProgress);
            catchUpLead = Math.max(0.5, direction * (target - floorAtReveal) - 0.5);
            return;
        }

        final int brakingFloor = (int) Math.round(floorCoordinate(direction * brakingStart, floorCount, floorProgress));
        final int leadInFloors = Math.max(1, Math.abs(target - brakingFloor));
        catchUpLead = leadInFloors;
        finalSequenceStartMillis = brakingMillis - FINAL_SEQUENCE_LEAD_MILLIS;
        finalSequenceStart = brakingStart - peakSpeed * FINAL_SEQUENCE_LEAD_MILLIS;
        finalSequenceFloor = beforeTarget((int) Math.round(floorCoordinate(direction * finalSequenceStart, floorCount, floorProgress))
                + direction * leadInFloors);
        final int accelerationFloor = (int) Math.round(floorCoordinate(direction * accelerationEnd, floorCount, floorProgress));
        final int accelerationEndFloor = beforeTarget(accelerationFloor + direction * leadInFloors);
        final int catchUpFloor = accelerationEndFloor - direction;
        final double additionalLeadDistance = Math.max(0,
                direction * (floorProgress.applyAsLong(Math.max(0, Math.min(floorCount - 1, catchUpFloor)))
                        - floorProgress.applyAsLong(accelerationFloor)));
        final double catchUpDistance = additionalLeadDistance / (CRUISE_CATCH_UP_RATE - 1);
        cruiseCatchUpEnd = Math.min(finalSequenceStart, accelerationEnd + catchUpDistance);
        catchUpMillis = elapsedAt(cruiseCatchUpEnd, acceleration);
        // Leave time to resume showing intermediate floors on a constrained cruise.
        final double pauseDistance = cruiseCatchUpEnd > accelerationEnd
                ? Math.min(peakSpeed * CRUISE_PAUSE_MILLIS, (finalSequenceStart - cruiseCatchUpEnd) / 2)
                : 0;
        cruiseResume = cruiseCatchUpEnd + pauseDistance;
    }

    private double cruiseDisplayProgress(double runProgress) {
        if (cruiseResume <= cruiseCatchUpEnd || runProgress <= cruiseCatchUpEnd) {
            return runProgress;
        }

        return cruiseCatchUpEnd + (finalSequenceStart - cruiseCatchUpEnd)
                * fractionComplete(runProgress - cruiseResume, finalSequenceStart - cruiseResume);
    }

    private double elapsedAt(double runProgress, double acceleration) {
        if (runProgress >= accelerationEnd) {
            return accelerationMillis + (runProgress - accelerationEnd) / peakSpeed;
        }
        final double distance = Math.max(0, runProgress - runStart);
        final double speedAtProgress = Math.sqrt(initialSpeed * initialSpeed + 2 * acceleration * distance);
        return speedAtProgress == 0 ? 0 : 2 * distance / (initialSpeed + speedAtProgress);
    }

    private int stepBetween(int firstFloor, int lastFloor, double fraction) {
        return firstFloor + direction * (int) (Math.max(0, (lastFloor - firstFloor) * direction)
                * fraction + 1E-9);
    }

    private static double fractionComplete(double elapsed, double duration) {
        return duration <= 0 ? 1 : Math.max(0, Math.min(1, elapsed / duration));
    }

    private static double acceleratingFraction(double fraction) {
        // Advance from the start and keep shortening the intervals until the sequence is complete.
        return fraction * (0.4 + 0.6 * fraction);
    }

    private int beforeTarget(int floor) {
        return direction > 0 ? Math.min(targetFloor - 1, floor) : Math.max(targetFloor + 1, floor);
    }

    private static double floorCoordinate(double progress, int floorCount, IntToLongFunction floorProgress) {
        int lowerFloor = 0;
        int upperFloor = floorCount - 1;
        while (upperFloor - lowerFloor > 1) {
            final int middle = (lowerFloor + upperFloor) >>> 1;
            if (floorProgress.applyAsLong(middle) <= progress) {
                lowerFloor = middle;
            } else {
                upperFloor = middle;
            }
        }
        final long lowerProgress = floorProgress.applyAsLong(lowerFloor);
        final long upperProgress = floorProgress.applyAsLong(upperFloor);
        if (progress <= lowerProgress) {
            return lowerFloor;
        }
        if (progress >= upperProgress) {
            return upperFloor;
        }
        return lowerFloor + (progress - lowerProgress) / (upperProgress - lowerProgress);
    }
}
