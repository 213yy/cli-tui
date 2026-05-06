package com.cli.example.feature;

import com.cli.tui.component.ScrollBar;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

/**
 * 滚动条功能 - 展示垂直与水平 ScrollBar 组件
 * 垂直滚动条旁配模拟长列表，支持方向键实时联动
 */
public class ScrollBarFeature extends FeatureAdapter {

    private static final int LIST_TOTAL = 20;
    private static final int LIST_VISIBLE = 8;
    private static final int H_SCROLL_VISIBLE = 30;
    private static final int H_SCROLL_TOTAL = 60;

    private final ScrollBar vScroll;
    private final ScrollBar hScroll;
    private int listScrollOffset = 0;

    private static final String[] ITEMS = new String[LIST_TOTAL];

    static {
        for (int i = 0; i < LIST_TOTAL; i++) {
            ITEMS[i] = "Item " + String.format("%02d", i + 1)
                + " - 模拟长列表内容行 " + (i + 1) + " [数据项说明文本]";
        }
    }

    public ScrollBarFeature() {
        super("ScrollBar", "滚动条 - 独立滚动指示器");
        this.vScroll = new ScrollBar('V', LIST_VISIBLE);
        this.hScroll = new ScrollBar('H', H_SCROLL_VISIBLE);
        vScroll.setValues(LIST_TOTAL, LIST_VISIBLE, 0);
        hScroll.setValues(H_SCROLL_TOTAL, H_SCROLL_VISIBLE, 0);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        vScroll.theme(colors);
        hScroll.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("ScrollBar 滚动条组件演示", innerW));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 垂直滚动条 + 模拟列表
        String[] vLines = vScroll.render().split("\n", -1);
        int listMaxW = Math.max(0, innerW - 3);

        for (int i = 0; i < LIST_VISIBLE; i++) {
            // 滚动条列
            if (i < vLines.length) {
                sb.append(vLines[i]);
            } else {
                sb.append(" ");
            }
            sb.append("  "); // 间隔

            // 列表内容
            int itemIdx = listScrollOffset + i;
            if (itemIdx < LIST_TOTAL) {
                String text = ITEMS[itemIdx];
                String truncated = listMaxW > 0 ? AnsiUtils.truncateToWidth(text, listMaxW) : "";
                sb.append(colors.fgAnsi()).append(truncated).append(AnsiEscapes.RESET);
                int pad = listMaxW - AnsiUtils.displayWidth(truncated);
                if (pad > 0) sb.append(" ".repeat(pad));
            } else {
                sb.append(" ".repeat(listMaxW));
            }
            sb.append("\n");
        }

        sb.append("\n");

        // 水平滚动条
        sb.append(colors.mutedFgAnsi())
            .append("  水平滚动条 (")
            .append(H_SCROLL_VISIBLE)
            .append("/")
            .append(H_SCROLL_TOTAL)
            .append(")")
            .append(AnsiEscapes.RESET)
            .append("\n");
        sb.append("  ").append(hScroll.render()).append("\n");

        // 水平内容预览（根据水平滚动偏移截取）
        String longText = "This is a long horizontal text for demonstrating the horizontal scroll bar. "
            + "Use left/right arrow keys to adjust the horizontal scroll offset.";
        int hOffset = hScroll.getScrollOffset();
        String visibleText = hOffset < longText.length()
            ? longText.substring(hOffset)
            : "";
        String hTruncated = innerW > 4 ? AnsiUtils.truncateToWidth(visibleText, innerW - 4) : "";
        sb.append("  ").append(colors.fgAnsi()).append(hTruncated).append(AnsiEscapes.RESET).append("\n");

        sb.append("\n");

        // 数值显示
        sb.append(colors.accentFgAnsi()).append("  >> ").append(AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("垂直偏移: ").append(AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(listScrollOffset).append(AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append(" / ").append(AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(Math.max(0, LIST_TOTAL - LIST_VISIBLE)).append(AnsiEscapes.RESET);
        sb.append("    ");
        sb.append(colors.fgAnsi()).append("水平偏移: ").append(AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(hScroll.getScrollOffset()).append(AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(AnsiUtils.centerText("[↑/↓] 调整垂直滚动  [←/→] 调整水平滚动  [R] 重置", innerW));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        int maxListOffset = Math.max(0, LIST_TOTAL - LIST_VISIBLE);

        if (key == KeyResolver.KEY_UP) {
            if (listScrollOffset > 0) {
                listScrollOffset--;
                vScroll.setValues(LIST_TOTAL, LIST_VISIBLE, listScrollOffset);
            }
        } else if (key == KeyResolver.KEY_DOWN) {
            if (listScrollOffset < maxListOffset) {
                listScrollOffset++;
                vScroll.setValues(LIST_TOTAL, LIST_VISIBLE, listScrollOffset);
            }
        } else if (key == KeyResolver.KEY_LEFT) {
            hScroll.handleKey(key);
        } else if (key == KeyResolver.KEY_RIGHT) {
            hScroll.handleKey(key);
        } else if (key == 'r' || key == 'R') {
            reset();
        }
    }

    @Override
    public void reset() {
        listScrollOffset = 0;
        vScroll.setValues(LIST_TOTAL, LIST_VISIBLE, 0);
        hScroll.setValues(H_SCROLL_TOTAL, H_SCROLL_VISIBLE, 0);
    }

    @Override
    public String getKeyHint() {
        return "↑↓←→ Scroll R=Reset";
    }
}
