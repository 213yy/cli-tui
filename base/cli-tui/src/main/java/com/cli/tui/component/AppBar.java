package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 底部命令栏组件 - 移动端/键盘驱动应用的底部操作区
 *
 * 特性：
 * - 底部固定位置显示操作按钮
 * - 支持图标 + 文本
 * - 支持溢出菜单（更多操作）
 * - 支持主要操作高亮
 */
public class AppBar extends BaseComponent {

    public static class AppBarAction {
        String label;
        String icon;
        boolean isPrimary;

        public AppBarAction(String label, String icon, boolean isPrimary) {
            this.label = label;
            this.icon = icon;
            this.isPrimary = isPrimary;
        }
    }

    private final List<AppBarAction> actions = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public AppBar(int width) {
        super("AppBar", width, 1);
    }

    public AppBar addAction(String label, String icon) {
        actions.add(new AppBarAction(label, icon, false));
                markDirty();
        return this;
    }

    public AppBar addPrimaryAction(String label, String icon) {
        actions.add(new AppBarAction(label, icon, true));
                markDirty();
        return this;
    }

    public AppBar theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String muted = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String reset = AnsiEscapes.RESET;

        int totalW = 0;
        List<String> renderedActions = new ArrayList<>();
        for (int i = 0; i < actions.size(); i++) {
            AppBarAction act = actions.get(i);
            String iconStr = act.icon.isEmpty() ? "" : act.icon;
            String display = iconStr + (iconStr.isEmpty() ? "" : " ") + act.label;
            int dw = AnsiUtils.displayWidth(display) + 2; // 前后各1空格
            renderedActions.add(display);
            totalW += dw;
            if (i < actions.size() - 1) totalW += 1; // 分隔符
        }

        int spacing = actions.size() > 1 ? (width - totalW) / (actions.size() - 1) : 0;
        int extraPad = width - totalW - spacing * Math.max(0, actions.size() - 1);

        int pos = 0;
        for (int i = 0; i < actions.size(); i++) {
            AppBarAction act = actions.get(i);
            String display = renderedActions.get(i);
            int dw = AnsiUtils.displayWidth(display) + 2;

            boolean isSelected = (i == selectedIndex);
            if (isSelected) {
                output.append(accent).append(AnsiEscapes.REVERSE);
            } else if (act.isPrimary) {
                output.append(accent);
            } else {
                output.append(fg);
            }
            output.append(" ").append(display).append(" ").append(reset);

            pos += dw;
            if (i < actions.size() - 1) {
                int gap = spacing + (extraPad > 0 ? 1 : 0);
                if (extraPad > 0) extraPad--;
                if (gap > 0) {
                    output.append(muted).append("│").append(reset);
                    pos += 1;
                    if (gap > 1) {
                        output.append(" ".repeat(gap - 1));
                        pos += gap - 1;
                    }
                }
            }
        }

        // 填充剩余空间
        if (pos < width) {
            output.append(" ".repeat(width - pos));
        }

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key == KeyResolver.KEY_LEFT || key == 'h') {
            selectedIndex = Math.max(0, selectedIndex - 1);
            markDirty();
            return true;
        } else if (key == KeyResolver.KEY_RIGHT || key == 'l') {
            selectedIndex = Math.min(actions.size() - 1, selectedIndex + 1);
            markDirty();
            return true;
        } else if (key == '\n' || key == '\r' || key == ' ') {
            return true;
        }
        return false;
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }
}
