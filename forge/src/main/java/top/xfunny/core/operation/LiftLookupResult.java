package top.xfunny.core.operation;

import org.mtr.core.data.Lift;
import org.mtr.core.data.Position;
import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.serializer.WriterBase;

/** 只把 ID 和 MTR 外观配置快照带回服务端，避免跨线程持有 MTR 模拟器里的 Lift。 */
public final class LiftLookupResult implements SerializedDataBase {
    public static final String KEY = "yte_lookup_lift";
    private static final String KEY_LIFT_ID = "lift_id";
    private static final String KEY_MTR_CONFIG = "mtr_config";

    private long liftId;
    private MtrLiftConfig mtrConfig;

    private LiftLookupResult(long liftId, MtrLiftConfig mtrConfig) {
        this.liftId = liftId;
        this.mtrConfig = mtrConfig;
    }

    public static LiftLookupResult find(Iterable<Lift> lifts, Position position) {
        for (final Lift lift : lifts) {
            if (lift.getFloorIndex(position) >= 0) {
                return new LiftLookupResult(lift.getId(), MtrLiftConfig.fromLift(lift));
            }
        }
        return new LiftLookupResult(0, null);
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
