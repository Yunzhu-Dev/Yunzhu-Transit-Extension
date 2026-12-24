package top.xfunny.mod.client.screen.base;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.*;
import org.mtr.mod.client.IDrawing;

import java.util.ArrayList;
import java.util.List;

/** 楼层和字库编辑器共用固定顺序的按钮，只有屏幕初始化时才重新注册控件。 */
public abstract class BaseLiftEditorScreen extends BaseScreen {
    private final List<ButtonWidgetExtension> buttons = new ArrayList<>();
    private final List<Runnable> buttonActions = new ArrayList<>();

    @Override
    protected final void init2() {
        // 部分运行环境下反射清理控件会失败，先停用旧按钮，避免翻页或切换标签后仍响应点击。
        for (final ButtonWidgetExtension button : buttons) {
            button.active = false;
            button.setVisibleMapped(false);
        }
        buttons.clear();
        super.init2();
        refreshControls();
    }

    // 两个标签页的按钮顺序一致。翻页时只更新已有控件，避免重复注册和旧楼层文字叠绘。
    protected final void refreshControls() {
        buttonActions.clear();
        layoutControls();
    }

    protected abstract void layoutControls();

    protected final void configureButton(int x, int y, int width, String key, Runnable action, boolean enabled) {
        configureButton(x, y, width, TextHelper.translatable(key), action, enabled);
    }

    protected final void configureButton(int x, int y, int width, MutableText text, Runnable action, boolean enabled) {
        final int index = buttonActions.size();
        buttonActions.add(action);
        final ButtonWidgetExtension button;
        if (index == buttons.size()) {
            button = new ButtonWidgetExtension(x, y, width, 20, text, b -> buttonActions.get(index).run());
            buttons.add(button);
            addChild(new ClickableWidget(button));
        } else {
            button = buttons.get(index);
            IDrawing.setPositionAndWidth(button, x, y, width);
            button.setMessage2(Text.cast(text));
        }
        button.active = enabled;
    }

}
