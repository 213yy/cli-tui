package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 模态框组件
 */
public class ModalComponent extends BaseComponent {

    private String title = "";
    private String message = "";
    private Component content;
    private ThemeColors themeColors;

    public ModalComponent(String title, int width, int height) {
        super("Modal", width, height);
        this.title = title;
    }

    public ModalComponent setMessage(String message) {
        this.message = message;
                markDirty();
        return this;
    }

    public ModalComponent setContent(Component content) {
        this.content = content;
                markDirty();
        return this;
    }

    public ModalComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String contentColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);

        // Top border
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(width - 2)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // Title
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        int titlePad = (width - 2 - AnsiUtils.displayWidth(title)) / 2;
        output.append(" ".repeat(titlePad));
        output.append(titleColor).append(AnsiEscapes.BOLD).append(title).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, width - 2 - titlePad - AnsiUtils.displayWidth(title))));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // Divider
        output.append(borderColor).append(borderChars.tRight()).append(borderChars.hLine(Math.max(0, width - 4))).append(borderChars.tLeft()).append(AnsiEscapes.RESET).append("\n");

        // Content
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
        output.append(contentColor).append(message.isEmpty() ? "" : message).append(AnsiEscapes.RESET);
        output.append(" ".repeat(Math.max(0, width - 3 - AnsiUtils.displayWidth(message))));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // Bottom
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }
}
