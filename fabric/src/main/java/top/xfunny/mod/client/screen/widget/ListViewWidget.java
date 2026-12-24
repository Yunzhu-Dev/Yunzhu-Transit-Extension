package top.xfunny.mod.client.screen.widget;

import org.jetbrains.annotations.NotNull;
import org.mtr.mapping.holder.MathHelper;
import org.mtr.mapping.holder.MutableText;
import org.mtr.mapping.mapper.ClickableWidgetExtension;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mapping.mapper.GuiDrawing;
import top.xfunny.mod.client.screen.GuiHelper;

import java.util.ArrayList;
import java.util.List;

public class ListViewWidget extends ClickableWidgetExtension {
    public static final int ENTRY_PADDING = 5;
    public static final int SCROLLBAR_WIDTH = 5;
    private final List<BaseListItem> entryList = new ArrayList<>();
    private final List<MappedWidget> visibleWidgets = new ArrayList<>();
    protected double currentScroll = 0;
    private boolean scrollbarDragging = false;
    private double scrollbarDragOffset = 0;
    private double wheelStep = 26;
    private int totalEntryHeight = 0;

    public ListViewWidget() {
        super(0, 0, 0, 0);
    }

    public ListViewWidget(int x, int y, int width, int height) {
        super(x, y, width, height);
    }

    public void setXYSize(int x, int y, int width, int height) {
        setX2(x);
        setY2(y);
        setWidth2(width);
        setHeightMapped(height);
        setScroll(currentScroll);
    }

    public void add(MutableText text, MappedWidget widget) {
        add(new ContentItem(text, widget));
    }

    public void add(BaseListItem listItem) {
        // O(1) 增量定位，renderContent 每帧会再次修正滚动位置
        listItem.positionChanged(getX2() + width - scrollbarWidth() - ENTRY_PADDING, getY2() + totalEntryHeight - (int) currentScroll);
        entryList.add(listItem);
        totalEntryHeight += listItem.height;
        setScroll(currentScroll);
    }

    public void addCategory(MutableText text) {
        add(new CategoryItem(text));
    }

    public void clear() {
        entryList.clear();
        visibleWidgets.clear();
        scrollbarDragging = false;
        totalEntryHeight = 0;
        setScroll(0);
    }

    @Override
    public void render(@NotNull GraphicsHolder graphicsHolder, int mouseX, int mouseY, float tickDelta) {
        GuiHelper.drawRectangle(new GuiDrawing(graphicsHolder), getX2(), getY2(), width, height, 0x4C4C4C4C);
        // vanilla 无 scissor 映射，经 GuiHelper 裁剪列表内容区（含滚动条）
        final boolean clipped = GuiHelper.tryEnableScissor(graphicsHolder, getX2(), getY2(), getX2() + width, getY2() + height);
        try {
            renderContent(graphicsHolder, mouseX, mouseY, tickDelta, clipped);
            renderScrollBar(graphicsHolder, mouseX, mouseY, tickDelta);
        } finally {
            if (clipped) GuiHelper.disableScissor(graphicsHolder);
        }
    }

    private void renderContent(GraphicsHolder graphicsHolder, int mouseX, int mouseY, float tickDelta, boolean clipped) {
        visibleWidgets.clear();
        GuiDrawing guiDrawing = new GuiDrawing(graphicsHolder);
        int incY = 0;
        int scrollbarWidth = scrollbarWidth();
        int listItemWidth = width - scrollbarWidth;

        // 无裁剪时只画完整行。视口较小时将首行对齐顶部，避免滚动到两行之间出现空白。
        int scroll = (int) currentScroll;
        wheelStep = 26;
        if (!clipped && totalEntryHeight > height && !entryList.isEmpty()) {
            final int rowHeight = entryList.get(0).height;
            if (rowHeight > 0 && height >= rowHeight && height < 2 * rowHeight) {
                // 只能显示一行时仍需让滚动条的两个端点对应首行和末行。
                wheelStep = (double) (totalEntryHeight - height) / (entryList.size() - 1);
                scroll = (int) Math.round(currentScroll / wheelStep) * rowHeight;
            }
        }
        for (BaseListItem listItem : entryList) {
            int entryY = getY2() + incY - scroll;
            final boolean visible = clipped
                    ? entryY + listItem.height > getY2() && entryY < getY2() + height
                    : entryY >= getY2() && entryY + listItem.height <= getY2() + height;
            listItem.setWidgetVisible(visible);
            if (visible) {
                listItem.positionChanged(getX2() + listItemWidth - ENTRY_PADDING, entryY);
                if (listItem instanceof ContentItem) {
                    final MappedWidget widget = ((ContentItem) listItem).widget;
                    if (widget != null) visibleWidgets.add(widget);
                }
                listItem.draw(graphicsHolder, guiDrawing, getX2(), entryY, listItemWidth, listItem.height, mouseX, mouseY, true, tickDelta);
            }
            incY += listItem.height;
        }
    }

    @Override
    public boolean mouseScrolled2(double mouseX, double mouseY, double amount) {
        double oldScroll = currentScroll;
        if (isMouseOver2(mouseX, mouseY) && contentOverflowed()) {
            amount *= wheelStep;
            setScroll(oldScroll - amount);
        }
        return oldScroll != currentScroll;
    }

    @Override
    public boolean mouseClicked2(double mouseX, double mouseY, int button) {
        // 只有点在滚动条 thumb 上才开启拖拽，并记录 grab offset，避免 thumb 跳到鼠标中心
        if (button == 0 && contentOverflowed() && isScrollbarThumbHover(mouseX, mouseY)) {
            scrollbarDragging = true;
            scrollbarDragOffset = mouseY - getScrollbarThumbY();
            return true;
        }

        // 仅分发给上一帧实际绘制的控件，搜索重建列表时同步清空。
        if (isMouseOver2(mouseX, mouseY)) {
            for (MappedWidget widget : visibleWidgets) {
                if (widget.mouseClicked(mouseX, mouseY, button)) return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged2(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (scrollbarDragging) {
            setScrollFromThumbPosition(mouseY - scrollbarDragOffset);
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseReleased2(double mouseX, double mouseY, int button) {
        scrollbarDragging = false;
        return false;
    }

    private void setScrollFromThumbPosition(double thumbTop) {
        int visibleHeight = getHeight2();
        double scrollbarHeight = getScrollbarThumbHeight();
        double trackHeight = visibleHeight - scrollbarHeight;
        if (trackHeight <= 0) {
            return;
        }
        setScroll((thumbTop - getY2()) / trackHeight * (totalEntryHeight - visibleHeight));
    }

    public void renderScrollBar(GraphicsHolder graphicsHolder, int mouseX, int mouseY, float tickDelta) {
        if (!contentOverflowed()) return;

        GuiDrawing guiDrawing = new GuiDrawing(graphicsHolder);
        double thumbY = getScrollbarThumbY();
        double thumbHeight = getScrollbarThumbHeight();

        GuiHelper.drawRectangle(guiDrawing, getX2() + getWidth2() - SCROLLBAR_WIDTH, thumbY, SCROLLBAR_WIDTH, thumbHeight, isScrollbarThumbHover(mouseX, mouseY) ? 0xFFD1D1D1 : 0xFF9F9F9F);
    }

    protected boolean contentOverflowed() {
        return totalEntryHeight > getHeight2();
    }

    private int scrollbarWidth() {
        return contentOverflowed() ? SCROLLBAR_WIDTH : 0;
    }

    private double getScrollbarThumbHeight() {
        int visibleHeight = getHeight2();
        return visibleHeight * ((double) visibleHeight / totalEntryHeight);
    }

    private double getScrollbarThumbY() {
        int visibleHeight = getHeight2();
        double thumbHeight = getScrollbarThumbHeight();
        double bottomOffset = currentScroll / (totalEntryHeight - visibleHeight);
        return getY2() + bottomOffset * (visibleHeight - thumbHeight);
    }

    private boolean isScrollbarThumbHover(double mouseX, double mouseY) {
        if (!contentOverflowed()) {
            return false;
        }
        double thumbY = getScrollbarThumbY();
        double thumbHeight = getScrollbarThumbHeight();
        return mouseX >= getX2() + getWidth2() - SCROLLBAR_WIDTH
                && mouseY >= thumbY
                && mouseX < getX2() + getWidth2()
                && mouseY < thumbY + thumbHeight;
    }

    public void setScroll(double scroll) {
        int maxScroll = Math.max(0, totalEntryHeight - getHeight2());
        currentScroll = MathHelper.clamp(scroll, 0, maxScroll);
    }
}
