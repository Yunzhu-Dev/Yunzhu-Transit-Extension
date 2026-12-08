package top.xfunny.mod.client.view;

import org.mtr.core.data.Lift;
import top.xfunny.mod.client.DynamicTextureCache;
import top.xfunny.mod.client.client_data.DynamicResource;
import top.xfunny.mod.client.resource.OtisSegmentTemplate;
import top.xfunny.mod.config.YteLiftConfigStore;

public final class OtisSegmentFloorDisplayView extends LiftFloorDisplayView {
    private Lift displayLift;
    public void setDisplayLift(Lift lift) { displayLift = lift; }

    @Override
    protected DynamicResource createTexture() {
        org.mtr.core.data.LiftFloor floor = displayLift.getCurrentFloor();
        long position = org.mtr.mod.Init.positionToBlockPos(floor.getPosition()).asLong();
        int[] masks = YteLiftConfigStore.getOtisSegmentConfig(displayLift.getId()).pattern(text, position);
        int resolution = org.mtr.mod.config.Config.getClient().getDynamicTextureResolution();
        return DynamicTextureCache.instance.getResource(textureId + "$segments_two_tubes_v2_"
                        + java.util.Arrays.toString(masks) + "_" + resolution, blockPos.asLong(),
                () -> OtisSegmentTemplate.generate(masks, font, fontSize, color));
    }
}
