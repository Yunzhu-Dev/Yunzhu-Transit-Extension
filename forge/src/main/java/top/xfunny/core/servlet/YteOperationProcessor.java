package top.xfunny.core.servlet;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.tool.Utilities;
import top.xfunny.core.operation.YteDataRequest;
import top.xfunny.core.operation.LiftLookupResult;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.core.operation.YteUpdateDataRequest;
import top.xfunny.core.simulation.YteSimulator;

public final class YteOperationProcessor {

    public static SerializedDataBase process(String key, SerializedDataBase data, YteSimulator simulator) {
        // MTR 已按楼层定位了电梯，在 YTE 的同一维度读取配置快照。
        if (LiftLookupResult.KEY.equals(key) && data instanceof LiftLookupResult) {
            final long id = ((LiftLookupResult) data).getLiftId();
            final YteLiftConfig config = simulator.liftConfigIdMap.get(id);
            return config == null ? new YteLiftConfig(id) :
                    new YteLiftConfig(new JsonReader(Utilities.getJsonObjectFromData(config)));
        }
        final JsonReader jsonReader = new JsonReader(Utilities.getJsonObjectFromData(data));

        switch (key) {
            case YteOperationType.GET_DATA:
                return new YteDataRequest(jsonReader, simulator).getData();
            case YteOperationType.UPDATE_DATA:
                return new YteUpdateDataRequest(jsonReader, simulator).update();
            default:
                return null;
        }
    }
}
