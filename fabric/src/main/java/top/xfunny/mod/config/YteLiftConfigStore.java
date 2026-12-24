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
 * 全局电梯配置存储，供 Mixin 快速访问
 * 由 YteSimulator (服务端) 和 YteData (客户端) 各自填充
 */
public final class YteLiftConfigStore {
    private static final Map<Long, String> scopedFontData = new ConcurrentHashMap<>();
    private static final Map<Long, Map<String, Map<String, String>>> scopedFonts = new ConcurrentHashMap<>();

    public static String getScopedDotFonts(long liftId) { return scopedFontData.getOrDefault(liftId, ""); }

    public static Map<String, String> getDotMatrixGlyphs(long liftId, top.xfunny.mod.lift.LiftDotMatrixProfile profile, String model) {
        String scope = top.xfunny.mod.lift.ScopedDotFonts.key(profile, model);
        Map<String, Map<String, String>> scopes = scopedFonts.getOrDefault(liftId, java.util.Collections.emptyMap());
        if (scopes.containsKey(scope)) return scopes.get(scope);
        // Preserve the original PAFC/C730N edits without broadcasting them to other models.
        if (!model.equals(top.xfunny.mod.lift.ScopedDotFonts.legacyOwner(profile))) return java.util.Collections.emptyMap();
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) return pafcFonts.getOrDefault(liftId, java.util.Collections.emptyMap());
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) return mitsubishiFonts.getOrDefault(liftId, java.util.Collections.emptyMap());
        MatrixData data = matrix(liftId, profile);
        return data == null ? java.util.Collections.emptyMap() : data.glyphs;
    }

    public static String getDotMatrixPattern(long liftId, long position, String label, top.xfunny.mod.lift.LiftDotMatrixProfile profile, String model) {
        String drawing;
        if (additional(profile)) { MatrixData data = matrix(liftId, profile); drawing = data == null ? null : data.drawings.get(position); }
        else drawing = (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC ? pafcDrawings : mitsubishiDrawings)
                .getOrDefault(liftId, java.util.Collections.emptyMap()).get(position);
        return drawing == null ? top.xfunny.mod.lift.LiftDotMatrix.pattern(label, getDotMatrixGlyphs(liftId, profile, model), profile, model) : drawing;
    }

    private static final Map<Long, Map<top.xfunny.mod.lift.LiftDotMatrixProfile, MatrixData>> additionalMatrices = new ConcurrentHashMap<>();
    private static final class MatrixData {
        private final String serialized;
        private final Map<Long, String> drawings;
        private final Map<String, String> glyphs;
        private MatrixData(String data, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
            serialized = data;
            drawings = top.xfunny.mod.lift.LiftDotMatrix.decode(data, profile.columns, profile.rows);
            glyphs = top.xfunny.mod.lift.LiftDotFont.decode(data, profile.rows);
        }
    }
    private static boolean additional(top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        return profile != top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC
                && profile != top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N;
    }
    private static MatrixData matrix(long liftId, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        return additionalMatrices.getOrDefault(liftId, java.util.Collections.emptyMap()).get(profile);
    }

    private static final Map<Long, top.xfunny.mod.lift.OtisSegmentConfig> otisSegments = new ConcurrentHashMap<>();
    public static top.xfunny.mod.lift.OtisSegmentConfig getOtisSegmentConfig(long liftId) {
        return otisSegments.getOrDefault(liftId, top.xfunny.mod.lift.OtisSegmentConfig.EMPTY);
    }
    private static final Map<Long, Map<String, String>> mitsubishiFonts = new ConcurrentHashMap<>();
    private static final Map<Long, Map<Long, String>> mitsubishiDrawings = new ConcurrentHashMap<>();

    public static String getDotMatrix(long liftId, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        if (additional(profile)) { MatrixData data = matrix(liftId, profile); return data == null ? "" : data.serialized; }
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) return getPafcDotMatrix(liftId);
        return top.xfunny.mod.lift.LiftDotMatrix.encode(mitsubishiDrawings.getOrDefault(liftId, java.util.Collections.emptyMap()), profile.columns)
                + top.xfunny.mod.lift.LiftDotFont.encode(mitsubishiFonts.getOrDefault(liftId, java.util.Collections.emptyMap()));
    }
    public static String getDotMatrixPattern(long liftId, long floorPosition, String label, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        if (additional(profile)) {
            MatrixData data = matrix(liftId, profile);
            String bits = data == null ? null : data.drawings.get(floorPosition);
            return bits == null ? top.xfunny.mod.lift.LiftDotMatrix.pattern(label,
                    data == null ? java.util.Collections.emptyMap() : data.glyphs, profile) : bits;
        }
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) return getPafcPattern(liftId, floorPosition, label);
        String bits = mitsubishiDrawings.getOrDefault(liftId, java.util.Collections.emptyMap()).get(floorPosition);
        return bits == null ? top.xfunny.mod.lift.LiftDotMatrix.pattern(label,
                mitsubishiFonts.getOrDefault(liftId, java.util.Collections.emptyMap()), profile) : bits;
    }

    public static boolean hasDotMatrixDrawing(long liftId, long floorPosition, top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        if (additional(profile)) { MatrixData data = matrix(liftId, profile); return data != null && data.drawings.containsKey(floorPosition); }
        return (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC ? pafcDrawings : mitsubishiDrawings)
                .getOrDefault(liftId, java.util.Collections.emptyMap()).containsKey(floorPosition);
    }

    private static final Map<Long, Map<String, String>> pafcFonts = new ConcurrentHashMap<>();
    private static final Map<Long, Map<Long, String>> pafcDrawings = new ConcurrentHashMap<>();
    public static String getPafcPattern(long liftId, long floorPosition, String label) {
        Map<Long, String> drawings = pafcDrawings.get(liftId);
        String bits = drawings == null ? null : drawings.get(floorPosition);
        return bits == null ? top.xfunny.mod.lift.LiftDotMatrix.pattern(label, pafcFonts.getOrDefault(liftId, java.util.Collections.emptyMap())) : bits;
    }
    public static String getPafcDotMatrix(long liftId) {
        Map<Long, String> drawings = pafcDrawings.get(liftId);
        return (drawings == null ? "" : top.xfunny.mod.lift.LiftDotMatrix.encode(drawings))
                + top.xfunny.mod.lift.LiftDotFont.encode(pafcFonts.getOrDefault(liftId, java.util.Collections.emptyMap()));
    }


    private static final Map<Long, Double> speedMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> accelerationMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> downSpeedMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> downAccelerationMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> adoDistanceMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> doorOpenDelaySecondsMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> levellingDistanceMap = new ConcurrentHashMap<>();
    private static final Map<Long, Double> levellingSpeedMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftMotionProfile> motionProfileMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftArrowMode> arrowModeMap = new ConcurrentHashMap<>();
    private static final Map<Long, Boolean> doorHoldEnabledMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftDoorButtonLightMode> doorButtonLightModeMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftFloorCancelMode> floorCancelModeMap = new ConcurrentHashMap<>();
    private static final Map<Long, Boolean> floorCancelWhileMovingMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftArrivalLanternTriggerMode> arrivalLanternTriggerModeMap = new ConcurrentHashMap<>();
    private static final Map<Long, LiftServiceMode> serviceModeMap = new ConcurrentHashMap<>();
    private static final Map<Long, String> liftNumberMap = new ConcurrentHashMap<>();

    private static final double DEFAULT_SPEED = 10.0;
    private static final double DEFAULT_ACCELERATION = 4.0;
    private static final double DEFAULT_ADO_DISTANCE = 0;
    private static final double DEFAULT_LEVELLING_DISTANCE = 0.3;
    private static final double DEFAULT_LEVELLING_SPEED = 0.2;

    private YteLiftConfigStore() {}

    public static void put(YteLiftConfig config) {
        final long liftId = config.getId();
        scopedFontData.put(liftId, config.getScopedDotFonts());
        Map<String, Map<String, String>> fonts = new java.util.LinkedHashMap<>();
        top.xfunny.mod.lift.ScopedDotFonts.decode(config.getScopedDotFonts()).forEach((key, data) -> {
            top.xfunny.mod.lift.LiftDotMatrixProfile profile = top.xfunny.mod.lift.LiftDotMatrixProfile.valueOf(key.substring(0, key.indexOf('/')));
            fonts.put(key, java.util.Collections.unmodifiableMap(top.xfunny.mod.lift.LiftDotFont.decode(data, profile.rows)));
        });
        scopedFonts.put(liftId, fonts);
        Map<top.xfunny.mod.lift.LiftDotMatrixProfile, MatrixData> formats = new java.util.EnumMap<>(top.xfunny.mod.lift.LiftDotMatrixProfile.class);
        for (top.xfunny.mod.lift.LiftDotMatrixProfile profile : top.xfunny.mod.lift.LiftDotMatrixProfile.values()) {
            if (additional(profile)) formats.put(profile, new MatrixData(config.getDotMatrix(profile), profile));
        }
        additionalMatrices.put(liftId, formats);
        otisSegments.put(liftId, new top.xfunny.mod.lift.OtisSegmentConfig(config.getOtisSeries3Segments()));
        String mitsubishiData = config.getDotMatrix(top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N);
        mitsubishiDrawings.put(liftId, top.xfunny.mod.lift.LiftDotMatrix.decode(mitsubishiData, top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N.columns));
        mitsubishiFonts.put(liftId, top.xfunny.mod.lift.LiftDotFont.decode(mitsubishiData));
        pafcDrawings.put(liftId, top.xfunny.mod.lift.LiftDotMatrix.decode(config.getPafcDotMatrix()));
        pafcFonts.put(liftId, top.xfunny.mod.lift.LiftDotFont.decode(config.getPafcDotMatrix()));

        put(liftId, config.getUpSpeed(), config.getDownSpeed(), config.getUpAcceleration(),
                config.getDownAcceleration(), config.getAdoDistance(), config.getLevellingDistance(),
                config.getLevellingSpeed(), config.getMotionProfile(), config.isDoorHoldEnabled(),
                config.getDoorButtonLightMode(), config.getFloorCancelMode(), config.isFloorCancelWhileMovingAllowed(),
                config.getArrivalLanternTriggerMode(), config.getServiceMode());
        doorOpenDelaySecondsMap.put(liftId, config.getDoorOpenDelaySeconds());
        arrowModeMap.put(liftId, config.getArrowMode());
        setLiftNumber(liftId, config.getLiftNumber());
    }

    public static void put(long liftId, double speed, double acceleration, double adoDistance, double levellingDistance, double levellingSpeed) {
        put(liftId, speed, speed, acceleration, acceleration, adoDistance, levellingDistance, levellingSpeed);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed) {
        put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration,
                adoDistance, levellingDistance, levellingSpeed, LiftMotionProfile.STANDARD);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile) {
        put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration,
                adoDistance, levellingDistance, levellingSpeed, motionProfile, false);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled) {
        put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, LiftDoorButtonLightMode.MOMENTARY,
                LiftFloorCancelMode.DOUBLE_CLICK, false);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
            boolean floorCancelWhileMoving) {
        put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                floorCancelWhileMoving, LiftArrivalLanternTriggerMode.DECELERATION);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
            double adoDistance, double levellingDistance, double levellingSpeed, LiftMotionProfile motionProfile,
            boolean doorHoldEnabled, LiftDoorButtonLightMode doorButtonLightMode, LiftFloorCancelMode floorCancelMode,
            boolean floorCancelWhileMoving, LiftArrivalLanternTriggerMode arrivalLanternTriggerMode) {
        put(liftId, upSpeed, downSpeed, upAcceleration, downAcceleration, adoDistance, levellingDistance,
                levellingSpeed, motionProfile, doorHoldEnabled, doorButtonLightMode, floorCancelMode,
                floorCancelWhileMoving, arrivalLanternTriggerMode, LiftServiceMode.NORMAL);
    }

    public static void put(long liftId, double upSpeed, double downSpeed, double upAcceleration, double downAcceleration,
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

    public static double getSpeed(long liftId) {
        return speedMap.getOrDefault(liftId, DEFAULT_SPEED);
    }

    public static double getAcceleration(long liftId) {
        return accelerationMap.getOrDefault(liftId, DEFAULT_ACCELERATION);
    }

    public static double getSpeed(long liftId, boolean down) {
        return down ? downSpeedMap.getOrDefault(liftId, getSpeed(liftId)) : getSpeed(liftId);
    }

    public static double getAcceleration(long liftId, boolean down) {
        return down ? downAccelerationMap.getOrDefault(liftId, getAcceleration(liftId)) : getAcceleration(liftId);
    }

    public static double getAdoDistance(long liftId) { return adoDistanceMap.getOrDefault(liftId, DEFAULT_ADO_DISTANCE); }

    public static long getDoorOpenDelayMillis(long liftId) {
        return Math.round(doorOpenDelaySecondsMap.getOrDefault(liftId, 0.0) * 1000);
    }

    public static double getLevellingDistance(long liftId) { return levellingDistanceMap.getOrDefault(liftId, DEFAULT_LEVELLING_DISTANCE); }

    public static double getLevellingSpeed(long liftId) { return levellingSpeedMap.getOrDefault(liftId, DEFAULT_LEVELLING_SPEED); }

    public static LiftMotionProfile getMotionProfile(long liftId) {
        return motionProfileMap.getOrDefault(liftId, LiftMotionProfile.STANDARD);
    }

    public static LiftArrowMode getArrowMode(long liftId) {
        return arrowModeMap.getOrDefault(liftId, LiftArrowMode.STANDARD);
    }

    public static boolean isDoorHoldEnabled(long liftId) {
        return doorHoldEnabledMap.getOrDefault(liftId, false);
    }

    public static LiftDoorButtonLightMode getDoorButtonLightMode(long liftId) {
        return doorButtonLightModeMap.getOrDefault(liftId, LiftDoorButtonLightMode.MOMENTARY);
    }

    public static LiftFloorCancelMode getFloorCancelMode(long liftId) {
        return floorCancelModeMap.getOrDefault(liftId, LiftFloorCancelMode.DOUBLE_CLICK);
    }

    public static boolean isFloorCancelWhileMovingAllowed(long liftId) {
        return floorCancelWhileMovingMap.getOrDefault(liftId, false);
    }

    public static LiftArrivalLanternTriggerMode getArrivalLanternTriggerMode(long liftId) {
        return arrivalLanternTriggerModeMap.getOrDefault(liftId, LiftArrivalLanternTriggerMode.DECELERATION);
    }

    public static LiftServiceMode getServiceMode(long liftId) {
        return serviceModeMap.getOrDefault(liftId, LiftServiceMode.NORMAL);
    }

    /**
     * 电梯编号（备注别名，非 MTR 的 liftId）。
     * 未设置时返回空字符串。
     */
    public static String getLiftNumber(long liftId) {
        return liftNumberMap.getOrDefault(liftId, "");
    }

    public static void setLiftNumber(long liftId, String liftNumber) {
        if (liftNumber == null || liftNumber.isEmpty()) {
            liftNumberMap.remove(liftId);
        } else {
            liftNumberMap.put(liftId, liftNumber);
        }
    }

    public static void remove(long liftId) {
        scopedFontData.remove(liftId);
        scopedFonts.remove(liftId);
        additionalMatrices.remove(liftId);
        pafcDrawings.remove(liftId);
        pafcFonts.remove(liftId);
        otisSegments.remove(liftId);
        mitsubishiFonts.remove(liftId);
        mitsubishiDrawings.remove(liftId);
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

    public static void clear() {
        scopedFontData.clear();
        scopedFonts.clear();
        additionalMatrices.clear();
        pafcDrawings.clear();
        pafcFonts.clear();
        otisSegments.clear();
        mitsubishiFonts.clear();
        mitsubishiDrawings.clear();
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
