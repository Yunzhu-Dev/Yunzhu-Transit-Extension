package top.xfunny.core.generated.data;

import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBaseWithId;
import org.mtr.core.serializer.WriterBase;

public abstract class YteLiftConfigSchema implements SerializedDataBaseWithId {

    protected long liftId;
    protected double speed;
    protected double acceleration;
    protected double downSpeed;
    protected double downAcceleration;
    protected boolean directionParametersLinked;
    protected String motionProfile;
    protected String arrowMode = "STANDARD";
    protected double adoDistance;
    protected double doorOpenDelaySeconds;
    protected double levellingDistance;
    protected double levellingSpeed;
    protected boolean doorHoldEnabled;
    protected String doorButtonLightMode;
    protected String floorCancelMode;
    protected boolean floorCancelWhileMoving;
    protected String arrivalLanternTriggerMode;
    protected String serviceMode;
    protected String liftNumber;
    protected String pafcDotMatrix = "";
    protected String mitsubishiDotMatrix = "";
    protected String otisSeries3Segments = "";
    protected String additionalDotMatrices = "";
    protected String scopedDotFonts = "";

    private static final String KEY_LIFT_ID = "lift_id";
    private static final String KEY_SPEED = "speed";
    private static final String KEY_ACCELERATION = "acceleration";
    private static final String KEY_DOWN_SPEED = "down_speed";
    private static final String KEY_DOWN_ACCELERATION = "down_acceleration";
    private static final String KEY_DIRECTION_PARAMETERS_LINKED = "direction_parameters_linked";
    private static final String KEY_MOTION_PROFILE = "motion_profile";
    private static final String KEY_ARROW_MODE = "arrow_mode";
    private static final String KEY_LEGACY_ARROW_OFF_WHEN_BRAKING = "arrow_off_when_braking";
    private static final String KEY_ADO_DISTANCE = "ado_distance";
    private static final String KEY_DOOR_OPEN_DELAY_SECONDS = "door_open_delay_seconds";
    private static final String KEY_DOOR_OPEN_DELAY_STEPS = "door_open_delay_steps";
    private static final String KEY_LEVELLING_DISTANCE = "levelling_distance";
    private static final String KEY_LEVELLING_SPEED = "levelling_speed";
    private static final String KEY_DOOR_HOLD_ENABLED = "door_hold_enabled";
    private static final String KEY_DOOR_BUTTON_LIGHT_MODE = "door_button_light_mode";
    private static final String KEY_FLOOR_CANCEL_MODE = "floor_cancel_mode";
    private static final String KEY_FLOOR_CANCEL_WHILE_MOVING = "floor_cancel_while_moving";
    private static final String KEY_ARRIVAL_LANTERN_TRIGGER_MODE = "arrival_lantern_trigger_mode";
    private static final String KEY_SERVICE_MODE = "service_mode";
    private static final String KEY_LIFT_NUMBER = "lift_number";

    public static final double DEFAULT_SPEED = 10.0;
    public static final double DEFAULT_ACCELERATION = 4.0;
    public static final double DEFAULT_ADO_DISTANCE = 0;
    public static final int MAX_DOOR_OPEN_DELAY_STEPS = 20;
    public static final int DOOR_OPEN_DELAY_STEP_MILLIS = 100;
    public static final double DEFAULT_LEVELLING_DISTANCE = 0.1;
    public static final double DEFAULT_LEVELLING_SPEED = 0.2;
    public static final double MIN_SPEED = 0.1;
    public static final double MAX_SPEED = 20.0;
    public static final double MIN_ACCELERATION = 0.1;
    public static final double MAX_ACCELERATION = 10.0;
    public static final double MIN_ADO_DISTANCE = 0;
    public static final double MAX_ADO_DISTANCE = 2;
    public static final double MIN_LEVELLING_DISTANCE = 0;
    public static final double MAX_LEVELLING_DISTANCE = 5;
    public static final double MIN_LEVELLING_SPEED = 0;
    public static final double MAX_LEVELLING_SPEED = 5;
    public static final double STEP = 0.5;
    public static final String DEFAULT_MOTION_PROFILE = "STANDARD";
    public static final String DEFAULT_DOOR_BUTTON_LIGHT_MODE = "MOMENTARY";
    public static final String DEFAULT_FLOOR_CANCEL_MODE = "DOUBLE_CLICK";
    public static final String DEFAULT_ARRIVAL_LANTERN_TRIGGER_MODE = "DECELERATION";
    public static final String DEFAULT_SERVICE_MODE = "NORMAL";
    public static final String DEFAULT_LIFT_NUMBER = "";

    protected YteLiftConfigSchema(long liftId, double speed, double acceleration, double adoDistance, double levellingDistance, double levellingSpeed) {
        this(liftId, speed, speed, acceleration, acceleration, true, adoDistance, levellingDistance, levellingSpeed,
                DEFAULT_MOTION_PROFILE, false);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed) {
        this(liftId, speed, downSpeed, acceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, DEFAULT_MOTION_PROFILE, false);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            String motionProfile) {
        this(liftId, speed, downSpeed, acceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, false);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            String motionProfile, boolean doorHoldEnabled) {
        this(liftId, speed, downSpeed, acceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                DEFAULT_DOOR_BUTTON_LIGHT_MODE, DEFAULT_FLOOR_CANCEL_MODE, false,
                DEFAULT_ARRIVAL_LANTERN_TRIGGER_MODE, DEFAULT_SERVICE_MODE, DEFAULT_LIFT_NUMBER);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            String motionProfile, boolean doorHoldEnabled, String doorButtonLightMode, String floorCancelMode,
            boolean floorCancelWhileMoving, String liftNumber) {
        this(liftId, speed, downSpeed, acceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                doorButtonLightMode, floorCancelMode, floorCancelWhileMoving,
                DEFAULT_ARRIVAL_LANTERN_TRIGGER_MODE, DEFAULT_SERVICE_MODE, liftNumber);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            String motionProfile, boolean doorHoldEnabled, String doorButtonLightMode, String floorCancelMode,
            boolean floorCancelWhileMoving, String arrivalLanternTriggerMode, String liftNumber) {
        this(liftId, speed, downSpeed, acceleration, downAcceleration, directionParametersLinked,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled,
                doorButtonLightMode, floorCancelMode, floorCancelWhileMoving,
                arrivalLanternTriggerMode, DEFAULT_SERVICE_MODE, liftNumber);
    }

    protected YteLiftConfigSchema(long liftId, double speed, double downSpeed, double acceleration, double downAcceleration,
            boolean directionParametersLinked, double adoDistance, double levellingDistance, double levellingSpeed,
            String motionProfile, boolean doorHoldEnabled, String doorButtonLightMode, String floorCancelMode,
            boolean floorCancelWhileMoving, String arrivalLanternTriggerMode, String serviceMode, String liftNumber) {
        this.liftId = liftId;
        this.speed = speed;
        this.acceleration = acceleration;
        this.downSpeed = downSpeed;
        this.downAcceleration = downAcceleration;
        this.directionParametersLinked = directionParametersLinked;
        this.motionProfile = motionProfile;
        this.adoDistance = adoDistance;
        this.levellingDistance = levellingDistance;
        this.levellingSpeed = levellingSpeed;
        this.doorHoldEnabled = doorHoldEnabled;
        this.doorButtonLightMode = doorButtonLightMode;
        this.floorCancelMode = floorCancelMode;
        this.floorCancelWhileMoving = floorCancelWhileMoving;
        this.arrivalLanternTriggerMode = arrivalLanternTriggerMode;
        this.serviceMode = serviceMode;
        this.liftNumber = liftNumber;
    }

    protected YteLiftConfigSchema(ReaderBase readerBase) {
        speed = DEFAULT_SPEED;
        acceleration = DEFAULT_ACCELERATION;
        downSpeed = DEFAULT_SPEED;
        downAcceleration = DEFAULT_ACCELERATION;
        directionParametersLinked = true;
        motionProfile = DEFAULT_MOTION_PROFILE;
        adoDistance = DEFAULT_ADO_DISTANCE;
        levellingDistance = DEFAULT_LEVELLING_DISTANCE;
        levellingSpeed = DEFAULT_LEVELLING_SPEED;
        doorHoldEnabled = false;
        doorButtonLightMode = DEFAULT_DOOR_BUTTON_LIGHT_MODE;
        floorCancelMode = DEFAULT_FLOOR_CANCEL_MODE;
        floorCancelWhileMoving = false;
        arrivalLanternTriggerMode = DEFAULT_ARRIVAL_LANTERN_TRIGGER_MODE;
        serviceMode = DEFAULT_SERVICE_MODE;
        liftNumber = DEFAULT_LIFT_NUMBER;
        updateData(readerBase);
    }

    @Override
    public void updateData(ReaderBase readerBase) {
        readerBase.unpackLong(KEY_LIFT_ID, value -> liftId = value);
        readerBase.unpackDouble(KEY_SPEED, value -> speed = value);
        readerBase.unpackDouble(KEY_ACCELERATION, value -> acceleration = value);
        downSpeed = readerBase.getDouble(KEY_DOWN_SPEED, speed);
        downAcceleration = readerBase.getDouble(KEY_DOWN_ACCELERATION, acceleration);
        directionParametersLinked = readerBase.getBoolean(KEY_DIRECTION_PARAMETERS_LINKED, true);
        motionProfile = readerBase.getString(KEY_MOTION_PROFILE, DEFAULT_MOTION_PROFILE);
        final String legacyArrowMode = readerBase.getBoolean(KEY_LEGACY_ARROW_OFF_WHEN_BRAKING, false)
                ? "OFF_WHEN_BRAKING" : "STANDARD";
        arrowMode = readerBase.getString(KEY_ARROW_MODE, legacyArrowMode);
        readerBase.unpackDouble(KEY_ADO_DISTANCE, value -> adoDistance = value);
        final double legacyDelay = Math.max(0, readerBase.getInt(KEY_DOOR_OPEN_DELAY_STEPS, 0))
                * (double) DOOR_OPEN_DELAY_STEP_MILLIS / 1000;
        doorOpenDelaySeconds = validateDoorOpenDelay(readerBase.getDouble(KEY_DOOR_OPEN_DELAY_SECONDS, legacyDelay));
        readerBase.unpackDouble(KEY_LEVELLING_DISTANCE, value -> levellingDistance = value);
        readerBase.unpackDouble(KEY_LEVELLING_SPEED, value -> levellingSpeed = value);
        doorHoldEnabled = readerBase.getBoolean(KEY_DOOR_HOLD_ENABLED, false);
        doorButtonLightMode = readerBase.getString(KEY_DOOR_BUTTON_LIGHT_MODE, DEFAULT_DOOR_BUTTON_LIGHT_MODE);
        floorCancelMode = readerBase.getString(KEY_FLOOR_CANCEL_MODE, DEFAULT_FLOOR_CANCEL_MODE);
        floorCancelWhileMoving = readerBase.getBoolean(KEY_FLOOR_CANCEL_WHILE_MOVING, false);
        arrivalLanternTriggerMode = readerBase.getString(
                KEY_ARRIVAL_LANTERN_TRIGGER_MODE, DEFAULT_ARRIVAL_LANTERN_TRIGGER_MODE);
        serviceMode = readerBase.getString(KEY_SERVICE_MODE, DEFAULT_SERVICE_MODE);
        liftNumber = readerBase.getString(KEY_LIFT_NUMBER, DEFAULT_LIFT_NUMBER);
        pafcDotMatrix = top.xfunny.mod.lift.LiftDotFont.normalize(readerBase.getString("pafc_dot_matrix", ""));
        mitsubishiDotMatrix = top.xfunny.mod.lift.LiftDotFont.normalize(readerBase.getString("mitsubishi_c730n_dot_matrix", ""), 11);
        otisSeries3Segments = top.xfunny.mod.lift.OtisSegmentConfig.normalize(readerBase.getString("otis_series_3_segments", ""));
        additionalDotMatrices = top.xfunny.mod.lift.AdditionalDotMatrices.encode(top.xfunny.mod.lift.AdditionalDotMatrices.decode(readerBase.getString("additional_dot_matrices", "")));
        scopedDotFonts = top.xfunny.mod.lift.ScopedDotFonts.encode(top.xfunny.mod.lift.ScopedDotFonts.decode(readerBase.getString("scoped_dot_fonts", "")));
    }

    @Override
    public void serializeData(WriterBase writerBase) {
        writerBase.writeLong(KEY_LIFT_ID, liftId);
        writerBase.writeDouble(KEY_SPEED, speed);
        writerBase.writeDouble(KEY_ACCELERATION, acceleration);
        writerBase.writeDouble(KEY_DOWN_SPEED, downSpeed);
        writerBase.writeDouble(KEY_DOWN_ACCELERATION, downAcceleration);
        writerBase.writeBoolean(KEY_DIRECTION_PARAMETERS_LINKED, directionParametersLinked);
        writerBase.writeString(KEY_MOTION_PROFILE, motionProfile);
        writerBase.writeString(KEY_ARROW_MODE, arrowMode);
        writerBase.writeDouble(KEY_ADO_DISTANCE, adoDistance);
        writerBase.writeDouble(KEY_DOOR_OPEN_DELAY_SECONDS, doorOpenDelaySeconds);
        writerBase.writeDouble(KEY_LEVELLING_DISTANCE, levellingDistance);
        writerBase.writeDouble(KEY_LEVELLING_SPEED, levellingSpeed);
        writerBase.writeBoolean(KEY_DOOR_HOLD_ENABLED, doorHoldEnabled);
        writerBase.writeString(KEY_DOOR_BUTTON_LIGHT_MODE, doorButtonLightMode);
        writerBase.writeString(KEY_FLOOR_CANCEL_MODE, floorCancelMode);
        writerBase.writeBoolean(KEY_FLOOR_CANCEL_WHILE_MOVING, floorCancelWhileMoving);
        writerBase.writeString(KEY_ARRIVAL_LANTERN_TRIGGER_MODE, arrivalLanternTriggerMode);
        writerBase.writeString(KEY_SERVICE_MODE, serviceMode);
        writerBase.writeString(KEY_LIFT_NUMBER, liftNumber);
        writerBase.writeString("pafc_dot_matrix", pafcDotMatrix);
        writerBase.writeString("mitsubishi_c730n_dot_matrix", mitsubishiDotMatrix);
        writerBase.writeString("otis_series_3_segments", otisSeries3Segments);
        writerBase.writeString("additional_dot_matrices", additionalDotMatrices);
        writerBase.writeString("scoped_dot_fonts", scopedDotFonts);
    }

    @Override
    public String getHexId() {
        return Long.toHexString(liftId);
    }

    @Override
    public boolean isValid() {
        return liftId != 0
                && speed >= MIN_SPEED && speed <= MAX_SPEED
                && acceleration >= MIN_ACCELERATION && acceleration <= MAX_ACCELERATION
                && downSpeed >= MIN_SPEED && downSpeed <= MAX_SPEED
                && downAcceleration >= MIN_ACCELERATION && downAcceleration <= MAX_ACCELERATION
                && adoDistance >= MIN_ADO_DISTANCE && adoDistance <= MAX_ADO_DISTANCE
                && levellingDistance >= MIN_LEVELLING_DISTANCE && levellingDistance <= MAX_LEVELLING_DISTANCE
                && levellingSpeed >= MIN_LEVELLING_SPEED && levellingSpeed <= MAX_LEVELLING_SPEED;
    }

    public long getId() {
        return liftId;
    }

    protected static double validateDoorOpenDelay(double seconds) {
        return Double.isFinite(seconds) && seconds > 0 ? seconds : 0;
    }
}
