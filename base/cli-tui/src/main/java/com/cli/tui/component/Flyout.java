package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 弹出菜单组件 - 点击按钮后弹出的操作面板
 *
 * 特性：
 * - 列表形式的操作项
 * - 支持图标 + 文本 + 快捷键
 * - 支持分隔线
 * - 支持选中高亮
 */
public class Flyout extends BaseComponent {

    public static class FlyoutItem {
        String label;
        String icon;
        String shortcut;
        boolean enabled;
        boolean isSeparator;

        public FlyoutItem(String label, String icon, String shortcut, boolean enabled) {
            this.label = label;
            this.icon = icon;
            this.shortcut = shortcut;
            this.enabled = enabled;
            this.isSeparator = false;
        }

        public static FlyoutItem separator() {
            FlyoutItem s = new FlyoutItem("", "", "", false);
            s.isSeparator = true;
            return s;
        }
    }

    private final List<FlyoutItem> items = new ArrayList<>();
    private int selectedIndex = 0;
    private boolean visible = false;
    private ThemeColors themeColors;

    public Flyout(int width, int height) {
        super("Flyout", width, height);
    }

    public Flyout addItem(String label, String icon, String shortcut) {
        items.add(new FlyoutItem(label, icon, shortcut, true));
                markDirty();
        return this;
    }

    public Flyout addItem(String label, String icon, String shortcut, boolean enabled) {
        items.add(new FlyoutItem(label, icon, shortcut, enabled));
                markDirty();
        return this;
    }

    public Flyout addSeparator() {
        items.add(FlyoutItem.separator());
                markDirty();
        return this;
    }

    public Flyout visible(boolean visible) {
        this.visible = visible;
        return this;
    }

    public boolean isVisible() {
        return visible;
    }

    public Flyout theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        if (!visible) return "";

        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String muted = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String reset = AnsiEscapes.RESET;
        int innerW = width - 2;

        // 顶边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");

        int visibleCount = Math.min(items.size(), height - 2);
        for (int i = 0; i < visibleCount; i++) {
            FlyoutItem item = items.get(i);
            if (item.isSeparator) {
                output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(reset).append("\n");
                continue;
            }

            boolean isSelected = (i == selectedIndex);
            String iconStr = item.icon.isEmpty() ? "  " : item.icon + " ";
            String labelPart = iconStr + item.label;
            int labelW = AnsiUtils.displayWidth(labelPart);
            int shortcutW = item.shortcut.isEmpty() ? 0 : AnsiUtils.displayWidth(item.shortcut) + 2;
            int pad = Math.max(0, innerW - 2 - labelW - shortcutW);

            output.append(borderColor).append(borderChars.vertical()).append(reset);
            if (isSelected) {
                output.append(accent).append(AnsiEscapes.REVERSE);
            }
            if (!item.enabled) {
                output.append(muted);
            }
            output.append(" ").append(labelPart).append(reset);
            output.append(" ".repeat(pad));
            if (!item.shortcut.isEmpty()) {
                if (isSelected) {
                    output.append(accent).append(AnsiEscapes.REVERSE);
                } else {
                    output.append(muted);
                }
                output.append(item.shortcut).append(reset);
            }
            output.append(" ").append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!visible) return false;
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
        } else if (key == '\n' || key == '\r' || key == ' ') {
            return true;
        } else if (key == 27) {
            visible = false;
            return true;
        }
        return false;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    private void skipNonSelectable(int direction) {
        while (selectedIndex >= 0 && selectedIndex < items.size() && items.get(selectedIndex).isSeparator) {
            selectedIndex += direction;
        }
        selectedIndex = Math.max(0, Math.min(items.size() - 1, selectedIndex));
    }
}
