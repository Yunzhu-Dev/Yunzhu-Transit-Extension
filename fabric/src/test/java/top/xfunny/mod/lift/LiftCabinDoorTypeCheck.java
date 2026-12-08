package top.xfunny.mod.lift;

import org.mtr.core.serializer.JsonReader;
import org.mtr.core.serializer.JsonWriter;
import org.mtr.libraries.com.google.gson.JsonObject;
import top.xfunny.core.data.YteLiftConfig;
import top.xfunny.mod.config.YteLiftConfigStore;

public final class LiftCabinDoorTypeCheck {
    public static void main(String[] args) {
        check(new YteLiftConfig(JsonReader.parse("{\"lift_id\":1}")).getCabinDoorType() == LiftCabinDoorType.CENTER,
                "legacy config keeps original doors");
        check(LiftCabinDoorType.fromSerializedName("future") == LiftCabinDoorType.CENTER, "unknown type fallback");
        for (LiftCabinDoorType type : LiftCabinDoorType.values()) {
            final YteLiftConfig config = new YteLiftConfig(43);
            config.setCabinDoorType(type);
            final JsonObject json = new JsonObject();
            config.serializeData(new JsonWriter(json));
            final YteLiftConfig restored = new YteLiftConfig(new JsonReader(json));
            check(restored.getCabinDoorType() == type, "serialized door type");
            YteLiftConfigStore.put(restored);
            check(YteLiftConfigStore.getCabinDoorType(43) == type, "renderer receives type");
            for (int i=0;i<=100;i++) {
                // Native model input is travel/.75, then its CONSTANT animation
                // converts it to a 12-pixel leaf translation.
                final float eased = LiftDoorAnimation.travel(i/100F)/.75F;
                final LiftCabinDoorPanels.Panel[] panels = LiftCabinDoorPanels.at(type, eased);
                check(panels.length == (type == LiftCabinDoorType.CENTER_TELESCOPIC ? 4 : 2), "leaf count");
                float totalWidth = 0;
                for (LiftCabinDoorPanels.Panel p : panels) {
                    totalWidth += p.maxX()-p.minX();
                    if (i==100) check(p.maxX()<=-12 || p.minX()>=12, "fully open doorway is clear");
                }
                check(Math.abs(totalWidth-24)<1E-5F, "total leaf width stays constant");
                if (i==0) {
                    check(panels[0].minX()==-12 && panels[panels.length-1].maxX()==12, "closed bounds");
                    for(int j=1;j<panels.length;j++) check(panels[j-1].maxX()==panels[j].minX(), "no closed gaps");
                }
                if(type==LiftCabinDoorType.CENTER_TELESCOPIC) {
                    check(panels[0].inward>panels[1].inward && panels[3].inward>panels[2].inward,
                            "outer leaves are inward");
                    check(Math.abs(panels[0].minX()+panels[3].maxX())<1E-5F, "symmetric opening");
                    check(Math.abs(panels[1].x-2*(panels[0].x+6))<1E-5F, "center fast/slow ratio");
                } else if(type==LiftCabinDoorType.SIDE_LEFT || type==LiftCabinDoorType.SIDE_RIGHT) {
                    int slow=type==LiftCabinDoorType.SIDE_LEFT?0:1;
                    check(panels[slow].inward>panels[1-slow].inward, "opening-side leaf is inward");
                    check(panels[1-slow].x==2*panels[slow].x, "side fast/slow ratio");
                }
            }
        }
        YteLiftConfigStore.remove(43);
        check(YteLiftConfigStore.getCabinDoorType(43)==LiftCabinDoorType.CENTER,"cache removal");
        System.out.println("Cabin door types: legacy defaults, serialization, cache, leaf coverage, clear opening and track ordering passed.");
    }

    private static void check(boolean condition, String message) {
        if(!condition) throw new AssertionError(message);
    }
}
