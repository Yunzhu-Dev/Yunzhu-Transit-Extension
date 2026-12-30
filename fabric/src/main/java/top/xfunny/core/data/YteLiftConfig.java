package top.xfunny.core.data;

import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.JsonReader;
import org.mtr.core.tool.Utilities;
import org.mtr.libraries.com.google.gson.JsonObject;
import javax.annotation.Nullable;
import top.xfunny.core.generated.data.YteLiftConfigSchema;
import top.xfunny.mod.lift.LiftArrivalLanternTriggerMode;
import top.xfunny.mod.lift.LiftArrowMode;
import top.xfunny.mod.lift.LiftDoorButtonLightMode;
import top.xfunny.mod.lift.LiftFloorCancelMode;
import top.xfunny.mod.lift.LiftMotionProfile;
import top.xfunny.mod.lift.LiftServiceMode;

public class YteLiftConfig extends YteLiftConfigSchema {
    // 图纸只保存可复用的配置，编号和当前服务模式由目标梯决定。
    public String toBlueprint() {
        final JsonObject json = Utilities.getJsonObjectFromData(this);
        json.remove("lift_id");
        json.remove("lift_number");
        json.remove("service_mode");
        return json.toString();
    }

    @Nullable
    public YteLiftConfig withBlueprint(String snapshot) {
        final JsonObject json = Utilities.parseJson(snapshot);
        if (!json.has("speed") || !json.has("acceleration")) {
            return null;
        }
        json.addProperty("lift_id", getId());
        final YteLiftConfig result = new YteLiftConfig(new JsonReader(json));
        result.setLiftNumber(getLiftNumber());
        result.setServiceMode(getServiceMode());
        return result.isValid() ? result : null;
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


    // getters
    // 电梯当前运行速度
    public double getSpeed() {
        return speed;
    }

    // 电梯当前加速度
    public double getAcceleration() {
        return acceleration;
    }

    // 上升速度
    public double getUpSpeed() { return speed; }

    // 下降速度
    public double getDownSpeed() { return directionParametersLinked ? speed : downSpeed; }

    // 上升加速度
    public double getUpAcceleration() { return acceleration; }

    // 下降加速度
    public double getDownAcceleration() { return directionParametersLinked ? acceleration : downAcceleration; }

    // 上下行参数共用（即将启用）
    public boolean areDirectionParametersLinked() { return directionParametersLinked; }

    // 平层策略设定
    public LiftMotionProfile getMotionProfile() { return LiftMotionProfile.fromSerializedName(motionProfile); }


    // 轿内显示屏箭头熄亮时点策略
    public LiftArrowMode getArrowMode() { return LiftArrowMode.fromSerializedName(arrowMode); }


    // 轿厢预开门距离
    public double getAdoDistance() { return adoDistance; }

    // 轿厢停稳后等待开门的时间
    public double getDoorOpenDelaySeconds() { return doorOpenDelaySeconds; }

    // 轿厢平层徐行长度
    public double getLevellingDistance() { return levellingDistance; }

    // 轿厢平层徐行速度
    public double getLevellingSpeed() { return levellingSpeed; }

    // 是否启用常开门
    public boolean isDoorHoldEnabled() { return doorHoldEnabled; }

    //轿厢内门按钮的亮灯方式（按下亮，松开灭 / 按下后延时保持亮 / 不由按压驱动，只看 automaticLightActive）
    public LiftDoorButtonLightMode getDoorButtonLightMode() {
        return LiftDoorButtonLightMode.fromSerializedName(doorButtonLightMode);
    }

    // 取消登记楼层的手势（双击 / 长按）
    public LiftFloorCancelMode getFloorCancelMode() {
        return LiftFloorCancelMode.fromSerializedName(floorCancelMode);
    }

    // 是否运行电梯运行状态下取消楼层
    public boolean isFloorCancelWhileMovingAllowed() { return floorCancelWhileMoving; }

    // 到站灯触发时机（计划弃用）
    public LiftArrivalLanternTriggerMode getArrivalLanternTriggerMode() {
        return LiftArrivalLanternTriggerMode.fromSerializedName(arrivalLanternTriggerMode);
    }

    // 服务模式 （NORMAL/INDEPENDENT/DRIVER）
    public LiftServiceMode getServiceMode() {
        return LiftServiceMode.fromSerializedName(serviceMode);
    }

    // 电梯轿厢别称
    public String getLiftNumber() { return liftNumber; }






    public void setSpeed(double speed) {
        this.speed = clamp(speed, MIN_SPEED, MAX_SPEED);
    }

    public void setAcceleration(double acceleration) {
        this.acceleration = clamp(acceleration, MIN_ACCELERATION, MAX_ACCELERATION);
    }

    public void setAdoDistance(double adoDistance) { this.adoDistance = clamp(adoDistance, MIN_ADO_DISTANCE, MAX_ADO_DISTANCE); }

    public void setDoorOpenDelaySeconds(double seconds) { doorOpenDelaySeconds = validateDoorOpenDelay(seconds); }

    public void setArrowMode(LiftArrowMode arrowMode) {
        this.arrowMode = arrowMode.name();
    }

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
