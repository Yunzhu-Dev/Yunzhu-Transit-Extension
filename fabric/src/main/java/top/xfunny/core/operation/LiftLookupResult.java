package top.xfunny.core.operation;

import org.mtr.core.data.Lift;
import org.mtr.core.data.Position;
import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.serializer.WriterBase;

/** 只把 ID 带回服务端，避免跨线程持有 MTR 模拟器里的 Lift。 */
public final class LiftLookupResult implements SerializedDataBase {
    public static final String KEY = "yte_lookup_lift";
    private long liftId;

    private LiftLookupResult(long liftId) {
        this.liftId = liftId;
    }

    public static LiftLookupResult find(Iterable<Lift> lifts, Position position) {
        for (final Lift lift : lifts) {
            if (lift.getFloorIndex(position) >= 0) {
                return new LiftLookupResult(lift.getId());
            }
        }
        return new LiftLookupResult(0);
    }

    public long getLiftId() {
        return liftId;
    }

    @Override
    public void updateData(ReaderBase reader) {
        reader.unpackLong("lift_id", value -> liftId = value);
    }

    @Override
    public void serializeData(WriterBase writer) {
        writer.writeLong("lift_id", liftId);
    }
}
