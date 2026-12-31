package top.xfunny.mod.client.resource;

import top.xfunny.mod.client.DynamicTextureCache;
import top.xfunny.mod.client.FontResourceGenerator;
import top.xfunny.mod.client.client_data.DynamicResource;

import java.awt.*;
import java.util.Locale;

public class TextureList {
    public static TextureList instance = new TextureList();

    public DynamicResource renderFont(String id, Long blockPos, String originalText, int textColor, Font font, float fontSize, float letterSpacing) {
        final String safeText = originalText == null ? "" : originalText;
        final String normalizedText = safeText.toUpperCase(Locale.ENGLISH);
        final String fontKey = FontList.instance.getFontKey(font);

        // 共享纹理 Key：仅由渲染属性（字体、字号、RGB 颜色、字距、归一化文本）决定，实现全图跨屏幕/跨槽位复用
        final String contentKey = fontKey
                + "|" + Float.floatToIntBits(fontSize)
                + "|" + (textColor & 0x00FFFFFF)
                + "|" + Float.floatToIntBits(letterSpacing)
                + "$" + normalizedText;

        // 兜底槽位 Key：仍按屏幕样式 ID 与方块坐标区分，保证每块屏/每个电梯槽位独立防闪烁
        final String screenUniqueId = id + "_" + blockPos;

        return DynamicTextureCache.instance.getSharedResource(
                contentKey,
                screenUniqueId,
                () -> FontResourceGenerator.generateNativeImage(safeText, textColor, font, fontSize, 0, letterSpacing)
        );
    }

    //弃用
    public DynamicResource getTestLiftPanelDisplay(String originalText, int textColor) {
        return DynamicTextureCache.instance.getResource(
                String.format("test_lift_panel_display_%s", originalText),
                null,
                () -> FontResourceGenerator.generateNativeImage(originalText, textColor, FontList.instance.getFont("testfont"), 4, 0, 4)
        );
    }
}
