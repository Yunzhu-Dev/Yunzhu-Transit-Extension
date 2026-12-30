package top.xfunny.core.operation;

import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.serializer.WriterBase;

/** 服务端请求：把图纸里的 MTR 电梯外观配置写回目标电梯。 */
public final class MtrLiftConfigApplyRequest implements SerializedDataBase {

    public static final String KEY = "yte_apply_mtr_lift_config";

    private static final String KEY_LIFT_ID = "lift_id";
    private static final String KEY_MTR_CONFIG = "mtr_config";

    private long liftId;
    private MtrLiftConfig mtrConfig;

    public MtrLiftConfigApplyRequest() {
    }

    public MtrLiftConfigApplyRequest(long liftId, MtrLiftConfig mtrConfig) {
        this.liftId = liftId;
        this.mtrConfig = mtrConfig;
    }

    public MtrLiftConfigApplyRequest(ReaderBase reader) {
        updateData(reader);
    }

    public long getLiftId() {
        return liftId;
    }

    public MtrLiftConfig getMtrConfig() {
        return mtrConfig;
    }

    @Override
    public void updateData(ReaderBase reader) {
        reader.unpackLong(KEY_LIFT_ID, value -> liftId = value);
        final ReaderBase child = reader.getChild(KEY_MTR_CONFIG);
        if (child != null) {
            mtrConfig = new MtrLiftConfig(child);
        }
    }

    @Override
    public void serializeData(WriterBase writer) {
        writer.writeLong(KEY_LIFT_ID, liftId);
        if (mtrConfig != null) {
            mtrConfig.serializeData(writer.writeChild(KEY_MTR_CONFIG));
        }
    }
}
