package top.xfunny.core.operation;

import org.mtr.core.serializer.ReaderBase;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.serializer.WriterBase;

/** MtrLiftConfigApplyRequest 的执行结果。 */
public final class MtrLiftConfigApplyResponse implements SerializedDataBase {

    private static final String KEY_SUCCESS = "success";

    private boolean success;

    public MtrLiftConfigApplyResponse() {
    }

    public MtrLiftConfigApplyResponse(boolean success) {
        this.success = success;
    }

    public boolean isSuccess() {
        return success;
    }

    @Override
    public void updateData(ReaderBase reader) {
        reader.unpackBoolean(KEY_SUCCESS, value -> success = value);
    }

    @Override
    public void serializeData(WriterBase writer) {
        writer.writeBoolean(KEY_SUCCESS, success);
    }
}
