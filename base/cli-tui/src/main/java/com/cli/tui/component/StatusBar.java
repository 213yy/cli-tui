package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 状态栏组件（无边框）
 */
public class StatusBar extends BaseComponent {

    private String leftText = "";
    private String centerText = "";
    private String rightText = "";
    private ThemeColors themeColors;
    private final List<Shortcut> shortcuts = new ArrayList<>();

    private record Shortcut(String key, String desc) {}

    public StatusBar(int width) {
        super("StatusBar", width, 1);
    }

    public StatusBar setLeftText(String text) {
        this.leftText = text;
                markDirty();
        return this;
    }

    public StatusBar setCenterText(String text) {
        this.centerText = text;
                markDirty();
        return this;
    }

    public StatusBar setRightText(String text) {
        this.rightText = text;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public StatusBar theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    /** 添加快捷键提示 */
    public StatusBar addShortcut(String key, String desc) {
        shortcuts.add(new Shortcut(key, desc));
                markDirty();
        return this;
    }

    /** 清空快捷键 */
    public StatusBar clearShortcuts() {
        shortcuts.clear();
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        // 如果有快捷键，构建快捷键行
        if (!shortcuts.isEmpty()) {
            return renderShortcutBar();
        }

        int innerWidth = width - 2; // 减去两个 | 分隔符
        if (innerWidth < 1) innerWidth = 1;

        int leftLen = AnsiUtils.displayWidth(leftText);
        int centerLen = AnsiUtils.displayWidth(centerText);
        int rightLen = AnsiUtils.displayWidth(rightText);

        // 布局: 左 | 中 | 右 — 右侧优先分配空间（放快捷键提示）
        int rightArea = Math.min(rightLen, innerWidth - 4); // 至少留 4 给左侧
        int leftArea = Math.min(leftLen, innerWidth - rightArea);
        int centerArea = Math.max(0, innerWidth - leftArea - rightArea);

        String leftPart = leftLen > leftArea
            ? AnsiUtils.truncateToWidth(leftText, leftArea)
            : AnsiUtils.padRight(leftText, leftArea);
        String rightPart = rightLen > rightArea
            ? AnsiUtils.truncateToWidth(rightText, rightArea)
            : AnsiUtils.padRight(rightText, rightArea);

        String centerPart;
        if (centerArea <= 0) {
            centerPart = "";
        } else if (centerLen <= centerArea) {
            centerPart = AnsiUtils.centerText(centerText, centerArea);
        } else if (centerArea < 4) {
            centerPart = AnsiUtils.truncateToWidth(centerText, centerArea);
        } else {
            centerPart = AnsiUtils.truncateToWidth(centerText, centerArea - 3) + "...";
        }

        // 内容行（无边框）
        output.append(leftPart);
        output.append("|");
        output.append(centerPart);
        output.append("|");
        output.append(rightPart);

        return output.toString();
    }

    /** 渲染快捷键提示栏 */
    private String renderShortcutBar() {
        StringBuilder sb = new StringBuilder();
        int innerWidth = width;

        // 背景色
        String bgAnsi = (themeColors != null) ? themeColors.statusBgAnsi() : AnsiEscapes.bg256(0, 120, 60);
        String fgAnsi = (themeColors != null) ? themeColors.statusFgAnsi() : AnsiEscapes.WHITE;

        sb.append(bgAnsi).append(fgAnsi);

        // 构建快捷键文本
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < shortcuts.size(); i++) {
            if (i > 0) text.append("  ");
            Shortcut sc = shortcuts.get(i);
            text.append(AnsiEscapes.BOLD).append(sc.key).append(RESET)
                .append(bgAnsi).append(fgAnsi)
                .append(" ").append(sc.desc);
        }

        String content = text.toString();
        int contentW = AnsiUtils.displayWidth(content);
        if (contentW < innerWidth) {
            sb.append(" ").append(content).append(" ".repeat(innerWidth - contentW - 1));
        } else {
            sb.append(" ").append(AnsiUtils.truncateToWidth(content, innerWidth - 1));
        }
        sb.append(RESET);
        return sb.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
