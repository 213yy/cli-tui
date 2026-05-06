package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 内容对话框组件 - 类似 Win11 确认弹窗
 *
 * 特性：
 * - 居中弹窗 + 遮罩（ dim 背景）
 * - 1-3 个操作按钮
 * - 标题 + 消息内容
 * - 比现有 Dialog 更规范
 */
public class ContentDialog extends BaseComponent {

    public static class DialogButton {
        String label;
        boolean isPrimary;

        public DialogButton(String label, boolean isPrimary) {
            this.label = label;
            this.isPrimary = isPrimary;
        }
    }

    private String title = "";
    private String message = "";
    private final List<DialogButton> buttons = new ArrayList<>();
    private int selectedButton = 0;
    private boolean visible = false;
    private ThemeColors themeColors;

    public ContentDialog(int width, int height) {
        super("ContentDialog", width, height);
    }

    public ContentDialog title(String title) {
        this.title = title;
        return this;
    }

    public ContentDialog message(String message) {
        this.message = message;
        return this;
    }

    public ContentDialog addButton(String label, boolean isPrimary) {
        buttons.add(new DialogButton(label, isPrimary));
                markDirty();
        return this;
    }

    public ContentDialog visible(boolean visible) {
        this.visible = visible;
        return this;
    }

    public boolean isVisible() {
        return visible;
    }

    public ContentDialog theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        if (!visible) return "";

        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String fg = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(200, 200, 200);
        String accent = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(68, 181, 255);
        String reset = AnsiEscapes.RESET;
        int innerW = width - 2;

        // 顶边框
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(reset).append("\n");

        // 标题行
        int titleW = AnsiUtils.displayWidth(title);
        int titlePad = Math.max(0, innerW - titleW);
        output.append(borderColor).append(borderChars.vertical()).append(reset);
        output.append(titleColor).append(AnsiEscapes.BOLD).append(title).append(reset);
        output.append(" ".repeat(titlePad));
        output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

        // 标题与内容分隔线
        output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft()).append(reset).append("\n");

        // 消息内容（自动换行）
        String[] msgLines = wrapText(message, innerW - 2);
        for (String line : msgLines) {
            int lw = AnsiUtils.displayWidth(line);
            int pad = Math.max(0, innerW - 2 - lw);
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            output.append(" ").append(fg).append(line).append(reset);
            output.append(" ".repeat(pad + 1));
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 按钮区
        if (!buttons.isEmpty()) {
            // 空行分隔
            output.append(borderColor).append(borderChars.vertical()).append(reset);
            output.append(" ".repeat(innerW));
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");

            // 按钮行（居中）
            StringBuilder btnLine = new StringBuilder();
            for (int i = 0; i < buttons.size(); i++) {
                if (i > 0) btnLine.append("  ");
                DialogButton btn = buttons.get(i);
                if (i == selectedButton) {
                    btnLine.append(accent).append(AnsiEscapes.REVERSE).append(" ").append(btn.label).append(" ").append(reset);
                } else if (btn.isPrimary) {
                    btnLine.append(accent).append(" ").append(btn.label).append(" ").append(reset);
                } else {
                    btnLine.append(fg).append(" ").append(btn.label).append(" ").append(reset);
                }
            }
            String btnStr = btnLine.toString();
            int btnW = AnsiUtils.displayWidth(btnStr);
            int btnPad = Math.max(0, innerW - btnW);
            int leftPad = btnPad / 2;
            int rightPad = btnPad - leftPad;

            output.append(borderColor).append(borderChars.vertical()).append(reset);
            output.append(" ".repeat(leftPad)).append(btnStr).append(" ".repeat(rightPad));
            output.append(borderColor).append(borderChars.vertical()).append(reset).append("\n");
        }

        // 底边框
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(reset);

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (!visible) return false;
        if (key == KeyResolver.KEY_LEFT || key == 'h') {
            selectedButton = Math.max(0, selectedButton - 1);
            return true;
        } else if (key == KeyResolver.KEY_RIGHT || key == 'l') {
            selectedButton = Math.min(buttons.size() - 1, selectedButton + 1);
            return true;
        } else if (key == '\n' || key == '\r' || key == ' ') {
            return true; // 确认选择
        } else if (key == 27) { // ESC 关闭
            visible = false;
            return true;
        }
        return false;
    }

    public int getSelectedButton() {
        return selectedButton;
    }

    private String[] wrapText(String text, int maxWidth) {
        if (text == null || text.isEmpty()) return new String[]{""};
        String[] paragraphs = text.split("\n", -1);
        List<String> lines = new ArrayList<>();
        for (String para : paragraphs) {
            while (AnsiUtils.displayWidth(para) > maxWidth) {
                String cut = AnsiUtils.truncateToWidth(para, maxWidth);
                lines.add(cut);
                int cutLen = cut.length();
                para = para.substring(cutLen);
            }
            lines.add(para);
        }
        return lines.toArray(new String[0]);
    }
}
