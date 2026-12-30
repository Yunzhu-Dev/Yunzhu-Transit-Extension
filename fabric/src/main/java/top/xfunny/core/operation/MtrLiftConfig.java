package top.xfunny.core.operation;

import org.mtr.core.data.Lift;
import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.serializer.WriterBase;
import org.mtr.core.tool.Angle;
import org.mtr.core.tool.EnumHelper;

/**
 * MTR 电梯的可复用外观配置（轿厢尺寸、偏移、双面门、样式、朝向）。
 * 不包含楼层拓扑与运行态，写入时只改这些字段，不替换 MTR 的 Lift 对象。
 */
public final class MtrLiftConfig implements SerializedDataBase {

    private static final String KEY_HEIGHT = "height";
    private static final String KEY_WIDTH = "width";
    private static final String KEY_DEPTH = "depth";
    private static final String KEY_OFFSET_X = "offset_x";
    private static final String KEY_OFFSET_Y = "offset_y";
    private static final String KEY_OFFSET_Z = "offset_z";
    private static final String KEY_IS_DOUBLE_SIDED = "is_double_sided";
    private static final String KEY_STYLE = "style";
    private static final String KEY_ANGLE = "angle";

    private double height = 3;
    private double width = 2;
    private double depth = 2;
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private boolean isDoubleSided;
    private String style = "";
    private String angle = Angle.E.name();

    public MtrLiftConfig() {
    }

    public MtrLiftConfig(ReaderBase reader) {
        updateData(reader);
    }

    public MtrLiftConfig(double height, double width, double depth,
            double offsetX, double offsetY, double offsetZ,
            boolean isDoubleSided, String style, String angle) {
        this.height = height;
        this.width = width;
        this.depth = depth;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.isDoubleSided = isDoubleSided;
        this.style = style == null ? "" : style;
        this.angle = angle == null ? Angle.E.name() : angle;
    }

    public static MtrLiftConfig fromLift(Lift lift) {
        final Angle liftAngle = lift.getAngle();
        final String liftStyle = lift.getStyle();
        return new MtrLiftConfig(
                lift.getHeight(),
                lift.getWidth(),
                lift.getDepth(),
                lift.getOffsetX(),
                lift.getOffsetY(),
                lift.getOffsetZ(),
                lift.getIsDoubleSided(),
                liftStyle == null ? "" : liftStyle,
                liftAngle == null ? Angle.E.name() : liftAngle.name()
        );
    }

    public void applyTo(Lift lift) {
        lift.setDimensions(height, width, depth, offsetX, offsetY, offsetZ);
        lift.setIsDoubleSided(isDoubleSided);
        lift.setStyle(style == null ? "" : style);
        lift.setAngle(EnumHelper.valueOf(Angle.E, angle == null ? "" : angle));
    }

    @Override
    public void updateData(ReaderBase reader) {
        reader.unpackDouble(KEY_HEIGHT, value -> height = value);
        reader.unpackDouble(KEY_WIDTH, value -> width = value);
        reader.unpackDouble(KEY_DEPTH, value -> depth = value);
        reader.unpackDouble(KEY_OFFSET_X, value -> offsetX = value);
        reader.unpackDouble(KEY_OFFSET_Y, value -> offsetY = value);
        reader.unpackDouble(KEY_OFFSET_Z, value -> offsetZ = value);
        reader.unpackBoolean(KEY_IS_DOUBLE_SIDED, value -> isDoubleSided = value);
        reader.unpackString(KEY_STYLE, value -> style = value);
        reader.unpackString(KEY_ANGLE, value -> angle = value);
    }

    @Override
    public void serializeData(WriterBase writer) {
        writer.writeDouble(KEY_HEIGHT, height);
        writer.writeDouble(KEY_WIDTH, width);
        writer.writeDouble(KEY_DEPTH, depth);
        writer.writeDouble(KEY_OFFSET_X, offsetX);
        writer.writeDouble(KEY_OFFSET_Y, offsetY);
        writer.writeDouble(KEY_OFFSET_Z, offsetZ);
        writer.writeBoolean(KEY_IS_DOUBLE_SIDED, isDoubleSided);
        writer.writeString(KEY_STYLE, style == null ? "" : style);
        writer.writeString(KEY_ANGLE, angle == null ? Angle.E.name() : angle);
    }

}
