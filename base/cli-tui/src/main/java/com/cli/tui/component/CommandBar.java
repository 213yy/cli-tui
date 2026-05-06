package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 命令栏组件 - 类似 Win11 文件资源管理器顶部命令栏
 *
 * 特性：
 * - 放置批量操作按钮（复制/粘贴/删除/新建等）
 * - 按钮间自动分隔
 * - 支持不可用状态
 */
public class CommandBar extends BaseComponent {

    public static class Command {
        String label;
        String shortcut;
        boolean enabled;

        public Command(String label, String shortcut, boolean enabled) {
            this.label = label;
            this.shortcut = shortcut;
            this.enabled = enabled;
        }
    }

    private final List<Command> commands = new ArrayList<>();
    private int selectedIndex = 0;
    private ThemeColors themeColors;

    public CommandBar(int width) {
        super("CommandBar", width, 1);
    }

    public CommandBar addCommand(String label, String shortcut) {
        commands.add(new Command(label, shortcut, true));
                markDirty();
        return this;
    }

    public CommandBar addCommand(String label, String shortcut, boolean enabled) {
        commands.add(new Command(label, shortcut, enabled));
                markDirty();
        return this;
    }

    public CommandBar theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String muted = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String reset = AnsiEscapes.RESET;

        int remainingW = width;
        for (int i = 0; i < commands.size(); i++) {
            Command cmd = commands.get(i);
            String display = cmd.label;
            if (cmd.shortcut != null && !cmd.shortcut.isEmpty()) {
                display += " (" + cmd.shortcut + ")";
            }
            int dw = AnsiUtils.displayWidth(display) + 2; // 前后空格

            if (remainingW < dw && i > 0) break;

            if (i > 0) {
                output.append(muted).append("│").append(reset);
                remainingW -= 1;
            }

            if (!cmd.enabled) {
                output.append(muted).append(" ").append(display).append(" ").append(reset);
            } else if (i == selectedIndex) {
                output.append(accent).append(AnsiEscapes.REVERSE)
                      .append(" ").append(display).append(" ")
                      .append(reset);
            } else {
                output.append(fg).append(" ").append(display).append(" ").append(reset);
            }
            remainingW -= dw;
        }

        if (remainingW > 0) {
            output.append(" ".repeat(remainingW));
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
            selectedIndex = Math.min(commands.size() - 1, selectedIndex + 1);
            markDirty();
            return true;
        }
        return false;
    }
}
