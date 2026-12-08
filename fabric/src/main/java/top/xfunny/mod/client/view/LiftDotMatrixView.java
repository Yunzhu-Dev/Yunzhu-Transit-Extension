package top.xfunny.mod.client.view;

import org.mtr.core.data.Lift;
import org.mtr.mapping.holder.*;
import top.xfunny.mod.client.DynamicTextureCache;
import top.xfunny.mod.config.YteLiftConfigStore;

/** Draws a profile-specific floor matrix while preserving the existing layout box. */
public class LiftDotMatrixView extends LiftFloorDisplayView {
    // Match the reference font: seven dot rows are about 1.2 times the arrow height.
    private static final float DISPLAY_SCALE = 0.95F;
    // Four times the previous resolution per axis, cropped to the lit grid.
    private final top.xfunny.mod.lift.LiftDotMatrixProfile profile;
    private final int[] dotPixels;
    private final boolean originalFontSizing;

    private static final int[] HITACHI_PIXELS = top.xfunny.mod.client.resource.PafcDotTemplate.createAbgrPixels(24);
    private static final class MitsubishiPixels {
        private static final int[] PIXELS = top.xfunny.mod.client.resource.MitsubishiDotTemplate.createAbgrPixels(
                top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N.dotWidth,
                top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N.dotHeight);
    }

    public LiftDotMatrixView() { this(top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC); }

    public LiftDotMatrixView(top.xfunny.mod.lift.LiftDotMatrixProfile profile) {
        this(profile, false);
    }

    public LiftDotMatrixView(top.xfunny.mod.lift.LiftDotMatrixProfile profile, boolean originalFontSizing) {
        this.profile = profile;
        this.originalFontSizing = originalFontSizing;
        if (originalFontSizing) setGravity(Gravity.CENTER_HORIZONTAL);
        if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) dotPixels = HITACHI_PIXELS;
        else if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.MITSUBISHI_C730N) dotPixels = MitsubishiPixels.PIXELS;
        else {
            dotPixels = new int[profile.dotWidth * profile.dotHeight];
            // Solid square mask; the fixture's original color is applied below.
            java.util.Arrays.fill(dotPixels, 0xFF000000);
        }
    }
    private Lift displayLift;
    private String fontModel;
    private float generatedOffset;

    public void setDisplayLift(Lift lift) { displayLift = lift; }

    @Override
    public void setBasicsAttributes(World world, BlockPos blockPos, Lift lift, java.awt.Font font, float fontSize, int color) {
        super.setBasicsAttributes(world, blockPos, lift, font, fontSize, color);
        displayLift = lift;
        BlockEntity entity = world.getBlockEntity(blockPos);
        fontModel = entity == null ? top.xfunny.mod.lift.ScopedDotFonts.legacyOwner(profile)
                : top.xfunny.mod.lift.LiftDotMatrixFixtures.fontModel(entity.data);
    }

    @Override
    protected void calculateSize() {
        org.mtr.core.data.LiftFloor floor = displayLift.getCurrentFloor();
        final long key = org.mtr.mod.Init.positionToBlockPos(floor.getPosition()).asLong();
        generatedOffset = YteLiftConfigStore.hasDotMatrixDrawing(displayLift.getId(), key, profile)
                ? 0 : profile.generatedCenterOffset(text);
        final String bits = YteLiftConfigStore.getDotMatrixPattern(displayLift.getId(), key, text, profile, fontModel);
        texture = DynamicTextureCache.instance.getResource(textureId + "$matrix_rect_template_v3_" + profile.name() + "_" + color + "_" + bits, blockPos.asLong(), () -> {
            int textureWidth = profile.textureWidth();
            int textureHeight = profile.textureHeight();
            NativeImage image = new NativeImage(NativeImageFormat.getAbgrMapped(), textureWidth, textureHeight, true);
            image.fillRect(0, 0, textureWidth, textureHeight, 0);
            for (int row = 0; row < profile.rows; row++) for (int col = 0; col < profile.columns; col++) {
                if (bits.charAt(row * profile.columns + col) == '1') {
                    int dotX = col * profile.pitchX, dotY = row * profile.pitchY;
                    for (int y = 0; y < profile.dotHeight; y++) for (int x = 0; x < profile.dotWidth; x++) {
                        int alpha = (dotPixels[y * profile.dotWidth + x] >>> 24) * (color >>> 24) / 255;
                        image.setPixelColor(dotX + x, dotY + y, alpha << 24 | color & 0xFF00
                                | color >>> 16 & 255 | (color & 255) << 16);
                    }
                }
            }
            return image;
        });
        // Remove the former transparent borders from the quad as well as the
        // image, preserving the dots' physical size, spacing and center.
        if (originalFontSizing) {
            // Match the original font's lit height within its padded dynamic texture.
            double sourceHeight = profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC ? 774.4219
                    : profile == top.xfunny.mod.lift.LiftDotMatrixProfile.HITACHI_MODERN ? 875
                    : profile == top.xfunny.mod.lift.LiftDotMatrixProfile.RYODEN ? 857.4219 : 850.59375;
            textHeight = height * fontSize * (float) sourceHeight / 12000;
            textWidth = fixedWidth = textHeight * profile.textureWidth() / profile.textureHeight();
        } else if (profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) {
            textWidth = fixedWidth = width * DISPLAY_SCALE * 86F / 88;
            textHeight = height * DISPLAY_SCALE * 54F / 136;
        } else {
            // Keep the seven-row height fixed; rectangular LEDs and independent
            // horizontal/vertical pitch determine the physical width.
            // Reference digits occupy about 70% of the black screen width.
            textHeight = height * 0.42F;
            textWidth = fixedWidth = textHeight * profile.textureWidth() / profile.textureHeight();
        }
        adaptMode = AdaptMode.FORCE_FIT_WIDTH;
    }

    @Override
    protected void calculateTextPositionX() {
        if (originalFontSizing) {
            // A cropped matrix is a physical canvas, not a padded font advance.
            textX = x + (width - textWidth) / 2;
        } else {
            super.calculateTextPositionX();
        }
        // Generated labels are centered independently of canvas parity;
        // hand-drawn full canvases keep exact coordinates.
        textX += generatedOffset * profile.pitchX * textWidth / profile.textureWidth();
    }

    @Override
    protected void calculateTextPositionY() {
        super.calculateTextPositionY();
        // Keep a gap of roughly two dot pitches below the arrow at this scale.
        if (!originalFontSizing && profile == top.xfunny.mod.lift.LiftDotMatrixProfile.PAFC) textY += height * 0.06F;
    }
}
