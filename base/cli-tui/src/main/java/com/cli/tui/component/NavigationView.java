package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 导航视图组件 - 类似 Win11 设置左侧导航
 *
 * 特性：
 * - 单栏应用主导航，比 Sidebar 更简洁
 * - 支持图标 + 文本
 * - 支持选中高亮和悬停效果
 * - 支持分隔线分组
 */
public class NavigationView extends BaseComponent {

    public static class NavItem {
        String label;
        String icon;
        boolean isHeader;
        boolean isSeparator;

        public NavItem(String label, String icon) {
            this.label = label;
            this.icon = icon;
            this.isHeader = false;
            this.isSeparator = false;
        }

        public static NavItem header(String title) {
            NavItem h = new NavItem(title, "");
            h.isHeader = true;
            return h;
        }

        public static NavItem separator() {
            NavItem s = new NavItem("", "");
            s.isSeparator = true;
            return s;
        }
    }

    private final List<NavItem> items = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public NavigationView(int width, int height) {
        super("NavigationView", width, height);
    }

    public NavigationView addItem(String label, String icon) {
        items.add(new NavItem(label, icon));
                markDirty();
        return this;
    }

    public NavigationView addHeader(String title) {
        items.add(NavItem.header(title));
                markDirty();
        return this;
    }

    public NavigationView addSeparator() {
        items.add(NavItem.separator());
                markDirty();
        return this;
    }

    public NavigationView theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public void setSelectedIndex(int index) {
        this.selectedIndex = Math.max(0, Math.min(items.size() - 1, index));
        markDirty();

    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String muted = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String highlightBg = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(40, 40, 60);
        String reset = AnsiEscapes.RESET;
        int innerW = width - 2;

        int visibleCount = Math.min(items.size(), height);
        for (int i = 0; i < visibleCount; i++) {
            NavItem item = items.get(i);

            if (item.isSeparator) {
                output.append(muted).append(borderChars.hLine(width)).append(reset);
            } else if (item.isHeader) {
                String headerText = " " + item.label;
                int hw = AnsiUtils.displayWidth(headerText);
                output.append(muted).append(headerText).append(reset);
                if (hw < width) {
                    output.append(" ".repeat(width - hw));
                }
            } else {
                boolean isSelected = (i == selectedIndex);
                String iconStr = item.icon.isEmpty() ? "  " : item.icon + " ";
                String text = iconStr + item.label;
                int tw = AnsiUtils.displayWidth(text);

                if (isSelected) {
                    output.append(highlightBg).append(accent);
                }
                output.append(" ").append(text).append(reset);
                int pad = width - 1 - tw;
                if (pad > 0) {
                    if (isSelected) output.append(highlightBg);
                    output.append(" ".repeat(pad));
                }
                output.append(reset);
            }
            if (i < visibleCount - 1) output.append("\n");
        }

        // 填充剩余行
        for (int i = visibleCount; i < height; i++) {
            output.append("\n").append(" ".repeat(width));
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key == KeyResolver.KEY_UP || key == 'k') {
            selectedIndex = Math.max(0, selectedIndex - 1);
            markDirty();
            skipNonSelectable(-1);
            return true;
        } else if (key == KeyResolver.KEY_DOWN || key == 'j') {
            selectedIndex = Math.min(items.size() - 1, selectedIndex + 1);
            markDirty();
            skipNonSelectable(1);
            return true;
        }
        return false;
    }

    private void skipNonSelectable(int direction) {
        while (selectedIndex >= 0 && selectedIndex < items.size()
               && (items.get(selectedIndex).isHeader || items.get(selectedIndex).isSeparator)) {
            selectedIndex += direction;
        }
        selectedIndex = Math.max(0, Math.min(items.size() - 1, selectedIndex));
    }
}
