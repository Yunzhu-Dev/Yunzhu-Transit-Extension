package top.xfunny.core.data;

import org.mtr.core.serializer.ReaderBase;
import top.xfunny.core.generated.data.YteLiftConfigSchema;
import top.xfunny.mod.lift.LiftArrivalLanternTriggerMode;
import top.xfunny.mod.lift.LiftDoorButtonLightMode;
import top.xfunny.mod.lift.LiftFloorCancelMode;
import top.xfunny.mod.lift.LiftMotionProfile;
import top.xfunny.mod.lift.LiftServiceMode;

public class YteLiftConfig extends YteLiftConfigSchema {
    public String getScopedDotFonts() { return scopedDotFonts; }
    public void setScopedDotFonts(String data) {
        scopedDotFonts = top.xfunny.mod.lift.ScopedDotFonts.encode(top.xfunny.mod.lift.ScopedDotFonts.decode(data));
    }
    public void setDotMatrixFont(top.xfunny.mod.lift.LiftDotMatrixProfile profile, String model, java.util.Map<String, String> glyphs) {
        java.util.Map<String, String> scopes = top.xfunny.mod.lift.ScopedDotFonts.decode(scopedDotFonts);
        scopes.put(top.xfunny.mod.lift.ScopedDotFonts.key(profile, model), top.xfunny.mod.lift.LiftDotFont.encode(glyphs, profile.rows));
        scopedDotFonts = top.xfunny.mod.lift.ScopedDotFonts.encode(scopes);
    }
    public String getOtisSeries3Segments() { return otisSeries3Segments; }
    public void setOtisSeries3Segments(String data) {
        otisSeries3Segments = top.xfunny.mod.lift.OtisSegmentConfig.normalize(data);
    }

    public String getDotMatrix(top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) return pafcDotMatrix;
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) return mitsubishiDotMatrix;
        return top.xfunny.mod.lift.AdditionalDotMatrices.decode(additionalDotMatrices).getOrDefault(profile, "");
    }
    public void setDotMatrix(top.xfunny.mod.lift.LiftDotMatrixProfile profile, String data) {
        String normalized = top.xfunny.mod.lift.LiftDotFont.normalize(data, profile);
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) pafcDotMatrix = normalized;
        else if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) mitsubishiDotMatrix = normalized;
        else {
            java.util.Map<top.xfunny.mod.lift.LiftDotMatrixProfile, String> entries = top.xfunny.mod.lift.AdditionalDotMatrices.decode(additionalDotMatrices);
            entries.put(profile, normalized);
            additionalDotMatrices = top.xfunny.mod.lift.AdditionalDotMatrices.encode(entries);
        }
    }

    public String getPafcDotMatrix() { return pafcDotMatrix; }
    public void setPafcDotMatrix(String data) {
        pafcDotMatrix = top.xfunny.mod.lift.LiftDotFont.normalize(data);
    }




    public YteLiftConfig(long liftId) {
        super(liftId, DEFAULT_SPEED, DEFAULT_ACCELERATION, DEFAULT_ADO_DISTANCE, DEFAULT_LEVELLING_DISTANCE, DEFAULT_LEVELLING_SPEED);
    }

    public YteLiftConfig(long liftId, double speed, double acceleration, double adoDistance, double levellingDistance, double levellingSpeed) {
        super(liftId, speed, acceleration, adoDistance, levellingDistance, levellingSpeed);
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed) {
        super(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed);
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            LiftMotionProfile motionProfile) {
        this(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, false);
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            LiftMotionProfile motionProfile, boolean doorHoldEnabled) {
        this(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                LiftDoorButtonLightMode.MOMENTARY, LiftFloorCancelMode.DOUBLE_CLICK, false,
                LiftArrivalLanternTriggerMode.DECELERATION, "");
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            LiftMotionProfile motionProfile, boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode,
            LiftFloorCancelMode floorCancelMode, boolean floorCancelWhileMoving, String liftNumber) {
        this(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                doorButtonLightMode, floorCancelMode, floorCancelWhileMoving,
                LiftArrivalLanternTriggerMode.DECELERATION, liftNumber);
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            LiftMotionProfile motionProfile, boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode,
            LiftFloorCancelMode floorCancelMode, boolean floorCancelWhileMoving,
            LiftArrivalLanternTriggerMode arrivalLanternTriggerMode, String liftNumber) {
        this(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                doorButtonLightMode, floorCancelMode, floorCancelWhileMoving,
                arrivalLanternTriggerMode, LiftServiceMode.NORMAL, liftNumber);
    }

    public YteLiftConfig(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            LiftMotionProfile motionProfile, boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode,
            LiftFloorCancelMode floorCancelMode, boolean floorCancelWhileMoving,
            LiftArrivalLanternTriggerMode arrivalLanternTriggerMode, LiftServiceMode serviceMode, String liftNumber) {
        super(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile.name(), doorHoldEnabled,
                doorButtonLightMode.name(), floorCancelMode.name(), floorCancelWhileMoving,
                arrivalLanternTriggerMode.name(), serviceMode.name(), liftNumber);
    }

    public YteLiftConfig(ReaderBase readerBase) {
        super(readerBase);
    }

    public double getSpeed() {
        return speed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getUpSpeed() { return speed; }

    public double getDownSpeed() { return directionParametersLinked ? speed : downSpeed; }

    public double getUpAcceleration() { return acceleration; }

    public double getDownAcceleration() { return directionParametersLinked ? acceleration : downAcceleration; }

    public boolean areDirectionParametersLinked() { return directionParametersLinked; }

    public LiftMotionProfile getMotionProfile() { return LiftMotionProfile.fromSerializedName(motionProfile); }

    public double getAdoDistance() { return adoDistance; }

    public double getDoorOpenDelaySeconds() { return doorOpenDelaySeconds; }

    public double getLevellingDistance() { return levellingDistance; }

    public double getLevellingSpeed() { return levellingSpeed; }

    public boolean isDoorHoldEnabled() { return doorHoldEnabled; }

    public LiftDoorButtonLightMode getDoorButtonLightMode() {
        return LiftDoorButtonLightMode.fromSerializedName(doorButtonLightMode);
    }

    public LiftFloorCancelMode getFloorCancelMode() {
        return LiftFloorCancelMode.fromSerializedName(floorCancelMode);
    }

    public boolean isFloorCancelWhileMovingAllowed() { return floorCancelWhileMoving; }

    public LiftArrivalLanternTriggerMode getArrivalLanternTriggerMode() {
        return LiftArrivalLanternTriggerMode.fromSerializedName(arrivalLanternTriggerMode);
    }

    public LiftServiceMode getServiceMode() {
        return LiftServiceMode.fromSerializedName(serviceMode);
    }

    public String getLiftNumber() { return liftNumber; }

    public void setSpeed(double speed) {
        this.speed = clamp(speed, MIN_SPEED, MAX_SPEED);
    }

    public void setAcceleration(double acceleration) {
        this.acceleration = clamp(acceleration, MIN_ACCELERATION, MAX_ACCELERATION);
    }

    public void setAdoDistance(double adoDistance) { this.adoDistance = clamp(adoDistance, MIN_ADO_DISTANCE, MAX_ADO_DISTANCE); }

    public void setDoorOpenDelaySeconds(double seconds) { doorOpenDelaySeconds = validateDoorOpenDelay(seconds); }

    public void setLevellingDistance(double levellingDistance) { this.levellingDistance = clamp(levellingDistance, MIN_LEVELLING_DISTANCE, MAX_LEVELLING_DISTANCE); }

    public void setLevellingSpeed(double levellingSpeed) { this.levellingSpeed = clamp(levellingSpeed, MIN_LEVELLING_SPEED, MAX_LEVELLING_SPEED); }

    public void setDoorHoldEnabled(boolean doorHoldEnabled) { this.doorHoldEnabled = doorHoldEnabled; }

    public void setDoorButtonLightMode(LiftDoorButtonLightMode doorButtonLightMode) {
        this.doorButtonLightMode = doorButtonLightMode.name();
    }

    public void setFloorCancelMode(LiftFloorCancelMode floorCancelMode) {
        this.floorCancelMode = floorCancelMode.name();
    }

    public void setFloorCancelWhileMovingAllowed(boolean floorCancelWhileMoving) {
        this.floorCancelWhileMoving = floorCancelWhileMoving;
    }

    public void setArrivalLanternTriggerMode(LiftArrivalLanternTriggerMode arrivalLanternTriggerMode) {
        this.arrivalLanternTriggerMode = arrivalLanternTriggerMode.name();
    }

    public void setServiceMode(LiftServiceMode serviceMode) {
        this.serviceMode = serviceMode.name();
    }

    public void setLiftNumber(String liftNumber) {
        this.liftNumber = liftNumber;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
