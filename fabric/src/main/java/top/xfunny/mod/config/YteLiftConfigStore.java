package top.xfunny.mod.config;

import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.lift.LiftArrivalLanternTriggerMode;
import top.xfunny.mod.lift.LiftArrowMode;
import top.xfunny.mod.lift.LiftDoorButtonLightMode;
import top.xfunny.mod.lift.LiftFloorCancelMode;
import top.xfunny.mod.lift.LiftMotionProfile;
import top.xfunny.mod.lift.LiftServiceMode;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 全局电梯配置存储，供 Mixin 与渲染层快速访问。
 * 服务端 (YteSimulator) 与客户端 (YteClientData) 各自写入独立存储槽，
 * 避免单人集成服同一 JVM 下客户端重置/切换维度误清空服务端其他维度的配置。
 */
public final class YteLiftConfigStore {

    private static final double DEFAULT_SPEED = 10.0;
    private static final double DEFAULT_ACCELERATION = 4.0;
    private static final double DEFAULT_ADO_DISTANCE = 0;
    private static final double DEFAULT_LEVELLING_DISTANCE = 0.3;
    private static final double DEFAULT_LEVELLING_SPEED = 0.2;

    private static final Store SERVER = new Store();
    private static final Store CLIENT = new Store();

    private YteLiftConfigStore() {}

    public static Store forSide(boolean isClientside) {
        return isClientside ? CLIENT : SERVER;
    }

    public static Store server() {
        return SERVER;
    }

    public static Store client() {
        return CLIENT;
    }

    public static void putServer(YteLiftConfig config) {
        SERVER.put(config);
    }

    public static void putClient(YteLiftConfig config) {
        CLIENT.put(config);
    }

    public static void removeServer(long liftId) {
        SERVER.remove(liftId);
    }

    public static void removeClient(long liftId) {
        CLIENT.remove(liftId);
    }

    public static void clearServer() {
        SERVER.clear();
    }

    public static void clearClient() {
        CLIENT.clear();
    }

    public static void put(YteLiftConfig config) {
        CLIENT.put(config);
    }

    public static void put(long liftId, double speed, double acceleration, double adoDistance, double levellingDistance, double levellingSpeed) {
        CLIENT.put(liftId, speed, acceleration, adoDistance, levellingDistance, levellingSpeed);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance, levellingSpeed);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance, levellingSpeed, motionProfile);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance, levellingSpeed, motionProfile, doorHoldEnabled);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
            boolean floorCancelWhileMoving) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode, floorCancelWhileMoving);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
            boolean floorCancelWhileMoving, LiftArrivalLanternTriggerMode arrivalLanternTriggerMode) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                floorCancelWhileMoving, arrivalLanternTriggerMode);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
            boolean floorCancelWhileMoving, LiftArrivalLanternTriggerMode arrivalLanternTriggerMode,
            LiftServiceMode serviceMode) {
        CLIENT.put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                floorCancelWhileMoving, arrivalLanternTriggerMode, serviceMode);
    }

    public static double getSpeed(long liftId) {
        return CLIENT.getSpeed(liftId);
    }

    public static double getAcceleration(long liftId) {
        return CLIENT.getAcceleration(liftId);
    }

    public static double getSpeed(long liftId, boolean down) {
        return CLIENT.getSpeed(liftId, down);
    }

    public static double getAcceleration(long liftId, boolean down) {
        return CLIENT.getAcceleration(liftId, down);
    }

    public static double getAdoDistance(long liftId) {
        return CLIENT.getAdoDistance(liftId);
    }

    public static long getDoorOpenDelayMillis(long liftId) {
        return CLIENT.getDoorOpenDelayMillis(liftId);
    }

    public static double getLevellingDistance(long liftId) {
        return CLIENT.getLevellingDistance(liftId);
    }

    public static double getLevellingSpeed(long liftId) {
        return CLIENT.getLevellingSpeed(liftId);
    }

    public static LiftMotionProfile getMotionProfile(long liftId) {
        return CLIENT.getMotionProfile(liftId);
    }

    public static LiftArrowMode getArrowMode(long liftId) {
        return CLIENT.getArrowMode(liftId);
    }

    public static boolean isDoorHoldEnabled(long liftId) {
        return CLIENT.isDoorHoldEnabled(liftId);
    }

    public static LiftDoorButtonLightMode getDoorButtonLightMode(long liftId) {
        return CLIENT.getDoorButtonLightMode(liftId);
    }

    public static LiftFloorCancelMode getFloorCancelMode(long liftId) {
        return CLIENT.getFloorCancelMode(liftId);
    }

    public static boolean isFloorCancelWhileMovingAllowed(long liftId) {
        return CLIENT.isFloorCancelWhileMovingAllowed(liftId);
    }

    public static LiftArrivalLanternTriggerMode getArrivalLanternTriggerMode(long liftId) {
        return CLIENT.getArrivalLanternTriggerMode(liftId);
    }

    public static LiftServiceMode getServiceMode(long liftId) {
        return CLIENT.getServiceMode(liftId);
    }

    /**
     * 电梯编号（备注别名，非 MTR 的 liftId）。
     * 未设置时返回空字符串。
     */
    public static String getLiftNumber(long liftId) {
        return CLIENT.getLiftNumber(liftId);
    }

    public static void setLiftNumber(long liftId, String liftNumber) {
        CLIENT.setLiftNumber(liftId, liftNumber);
    }

    public static void remove(long liftId) {
        CLIENT.remove(liftId);
    }

    public static void clear() {
        CLIENT.clear();
    }

    public static final class Store {

        private final Map<Long, Double> speedMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> accelerationMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> downSpeedMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> downAccelerationMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> adoDistanceMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> doorOpenDelaySecondsMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> levellingDistanceMap = new ConcurrentHashMap<>();
        private final Map<Long, Double> levellingSpeedMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftMotionProfile> motionProfileMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftArrowMode> arrowModeMap = new ConcurrentHashMap<>();
        private final Map<Long, Boolean> doorHoldEnabledMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftDoorButtonLightMode> doorButtonLightModeMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftFloorCancelMode> floorCancelModeMap = new ConcurrentHashMap<>();
        private final Map<Long, Boolean> floorCancelWhileMovingMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftArrivalLanternTriggerMode> arrivalLanternTriggerModeMap = new ConcurrentHashMap<>();
        private final Map<Long, LiftServiceMode> serviceModeMap = new ConcurrentHashMap<>();
        private final Map<Long, String> liftNumberMap = new ConcurrentHashMap<>();

        private Store() {}

        public void put(YteLiftConfig config) {
            final long liftId = config.getId();
            put(liftId, config.getUpSpeed(), config.getDownSpeed(), config.getUpAcceleration(),
                    config.getDownAcceleration(), config.getAdoDistance(), config.getLevellingDistance(),
                    config.getLevellingSpeed(), config.getMotionProfile(), config.isDoorHoldEnabled(),
                    config.getDoorButtonLightMode(), config.getFloorCancelMode(), config.isFloorCancelWhileMovingAllowed(),
                    config.getArrivalLanternTriggerMode(), config.getServiceMode());
            doorOpenDelaySecondsMap.put(liftId, config.getDoorOpenDelaySeconds());
            arrowModeMap.put(liftId, config.getArrowMode());
            setLiftNumber(liftId, config.getLiftNumber());
        }

        public void put(long liftId, double speed, double acceleration, double adoDistance, double levellingDistance, double levellingSpeed) {
            put(liftId, speed, speed, acceleration, acceleration, adoDistance, levellingDistance, levellingSpeed);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed) {
            put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration,
                    adoDistance, levellingDistance, levellingSpeed, LiftMotionProfile.STANDARD);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile) {
            put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration,
                    adoDistance, levellingDistance, levellingSpeed, motionProfile, false);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
                boolean doorHoldEnabled) {
            put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                    levellingSpeed, motionProfile, doorHoldEnabled, LiftDoorButtonLightMode.MOMENTARY,
                    LiftFloorCancelMode.DOUBLE_CLICK, false);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
                boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
                boolean floorCancelWhileMoving) {
            put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                    levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                    floorCancelWhileMoving, LiftArrivalLanternTriggerMode.DECELERATION);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
                boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
                boolean floorCancelWhileMoving, LiftArrivalLanternTriggerMode arrivalLanternTriggerMode) {
            put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                    levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                    floorCancelWhileMoving, arrivalLanternTriggerMode, LiftServiceMode.NORMAL);
        }

        public void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
                double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
                boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
                boolean floorCancelWhileMoving, LiftArrivalLanternTriggerMode arrivalLanternTriggerMode,
                LiftServiceMode serviceMode) {
            speedMap.put(liftId, upSpeed);
            downSpeedMap.put(liftId, downSpeed);
            accelerationMap.put(liftId, upAcceleration);
            downAccelerationMap.put(liftId, downAcceleration);
            adoDistanceMap.put(liftId, adoDistance);
            levellingDistanceMap.put(liftId, levellingDistance);
            levellingSpeedMap.put(liftId, levellingSpeed);
            motionProfileMap.put(liftId, motionProfile);
            doorHoldEnabledMap.put(liftId, doorHoldEnabled);
            doorButtonLightModeMap.put(liftId, doorButtonLightMode);
            floorCancelModeMap.put(liftId, floorCancelMode);
            floorCancelWhileMovingMap.put(liftId, floorCancelWhileMoving);
            arrivalLanternTriggerModeMap.put(liftId, arrivalLanternTriggerMode);
            serviceModeMap.put(liftId, serviceMode);
        }

        public double getSpeed(long liftId) {
            return speedMap.getOrDefault(liftId, DEFAULT_SPEED);
        }

        public double getAcceleration(long liftId) {
            return accelerationMap.getOrDefault(liftId, DEFAULT_ACCELERATION);
        }

        public double getSpeed(long liftId, boolean down) {
            return down ? downSpeedMap.getOrDefault(liftId, getSpeed(liftId)) : getSpeed(liftId);
        }

        public double getAcceleration(long liftId, boolean down) {
            return down ? downAccelerationMap.getOrDefault(liftId, getAcceleration(liftId)) : getAcceleration(liftId);
        }

        public double getAdoDistance(long liftId) {
            return adoDistanceMap.getOrDefault(liftId, DEFAULT_ADO_DISTANCE);
        }

        public long getDoorOpenDelayMillis(long liftId) {
            return Math.round(doorOpenDelaySecondsMap.getOrDefault(liftId, 0.0) * 1000);
        }

        public double getLevellingDistance(long liftId) {
            return levellingDistanceMap.getOrDefault(liftId, DEFAULT_LEVELLING_DISTANCE);
        }

        public double getLevellingSpeed(long liftId) {
            return levellingSpeedMap.getOrDefault(liftId, DEFAULT_LEVELLING_SPEED);
        }

        public LiftMotionProfile getMotionProfile(long liftId) {
            return motionProfileMap.getOrDefault(liftId, LiftMotionProfile.STANDARD);
        }

        public LiftArrowMode getArrowMode(long liftId) {
            return arrowModeMap.getOrDefault(liftId, LiftArrowMode.STANDARD);
        }

        public boolean isDoorHoldEnabled(long liftId) {
            return doorHoldEnabledMap.getOrDefault(liftId, false);
        }

        public LiftDoorButtonLightMode getDoorButtonLightMode(long liftId) {
            return doorButtonLightModeMap.getOrDefault(liftId, LiftDoorButtonLightMode.MOMENTARY);
        }

        public LiftFloorCancelMode getFloorCancelMode(long liftId) {
            return floorCancelModeMap.getOrDefault(liftId, LiftFloorCancelMode.DOUBLE_CLICK);
        }

        public boolean isFloorCancelWhileMovingAllowed(long liftId) {
            return floorCancelWhileMovingMap.getOrDefault(liftId, false);
        }

        public LiftArrivalLanternTriggerMode getArrivalLanternTriggerMode(long liftId) {
            return arrivalLanternTriggerModeMap.getOrDefault(liftId, LiftArrivalLanternTriggerMode.DECELERATION);
        }

        public LiftServiceMode getServiceMode(long liftId) {
            return serviceModeMap.getOrDefault(liftId, LiftServiceMode.NORMAL);
        }

        public String getLiftNumber(long liftId) {
            return liftNumberMap.getOrDefault(liftId, "");
        }

        public void setLiftNumber(long liftId, String liftNumber) {
            if (liftNumber == null || liftNumber.isEmpty()) {
                liftNumberMap.remove(liftId);
            } else {
                liftNumberMap.put(liftId, liftNumber);
            }
        }

        public void remove(long liftId) {
            speedMap.remove(liftId);
            accelerationMap.remove(liftId);
            downSpeedMap.remove(liftId);
            downAccelerationMap.remove(liftId);
            adoDistanceMap.remove(liftId);
            doorOpenDelaySecondsMap.remove(liftId);
            levellingDistanceMap.remove(liftId);
            levellingSpeedMap.remove(liftId);
            motionProfileMap.remove(liftId);
            arrowModeMap.remove(liftId);
            doorHoldEnabledMap.remove(liftId);
            doorButtonLightModeMap.remove(liftId);
            floorCancelModeMap.remove(liftId);
            floorCancelWhileMovingMap.remove(liftId);
            arrivalLanternTriggerModeMap.remove(liftId);
            serviceModeMap.remove(liftId);
            liftNumberMap.remove(liftId);
        }

        public void clear() {
            speedMap.clear();
            accelerationMap.clear();
            downSpeedMap.clear();
            downAccelerationMap.clear();
            adoDistanceMap.clear();
            doorOpenDelaySecondsMap.clear();
            levellingDistanceMap.clear();
            levellingSpeedMap.clear();
            motionProfileMap.clear();
            arrowModeMap.clear();
            doorHoldEnabledMap.clear();
            doorButtonLightModeMap.clear();
            floorCancelModeMap.clear();
            floorCancelWhileMovingMap.clear();
            arrivalLanternTriggerModeMap.clear();
            serviceModeMap.clear();
            liftNumberMap.clear();
        }
    }
}
