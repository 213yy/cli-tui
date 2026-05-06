package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 文本域组件
 */
public class TextareaComponent extends BaseComponent {

    private String text = "";
    private String placeholder = "Enter text...";
    private int cursorPosition = 0;
    private ThemeColors themeColors;

    public TextareaComponent(int width, int height) {
        super("Textarea", width, height);
    }

    public TextareaComponent setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
                markDirty();
        return this;
    }

    public TextareaComponent setText(String text) {
        this.text = text;
        this.cursorPosition = Math.min(cursorPosition, text.length());
                markDirty();
        return this;
    }

    public String getText() {
        return text;
    }

    public TextareaComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String textColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String placeholderColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        // Top border
        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(width - 2)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        String displayText = text.isEmpty() ? placeholder : text;
        int innerW = width - 2;
        int contentW = innerW - 2; // 左右各1空格
        boolean showCursor = text.isEmpty() && cursorPosition < contentW;
        int cursorExtra = showCursor ? 1 : 0;

        // 按换行拆分，逐行渲染
        String[] textLines = displayText.split("\n", -1);

        // Content lines
        for (int line = 0; line < height - 2; line++) {
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append(" ");
            if (line < textLines.length) {
                int maxContent = contentW - (line == 0 ? cursorExtra : 0);
                String lineText = textLines[line];
                String lineContent = lineText.substring(0, Math.min(lineText.length(), maxContent));
                int contentLen = lineContent.length();
                if (text.isEmpty()) {
                    output.append(placeholderColor).append(lineContent).append(AnsiEscapes.RESET);
                } else {
                    output.append(textColor).append(lineContent).append(AnsiEscapes.RESET);
                }
                // Cursor 只在第一行显示
                if (line == 0 && showCursor) {
                    output.append(AnsiEscapes.REVERSE).append("_").append(AnsiEscapes.RESET);
                }
                output.append(" ".repeat(Math.max(0, contentW - contentLen - (line == 0 ? cursorExtra : 0))));
            } else {
                output.append(" ".repeat(contentW));
            }
            output.append(" ").append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // Bottom border
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        if (key >= 32 && key < 127) {
            String before = text.substring(0, cursorPosition);
            String after = text.substring(cursorPosition);
            text = before + (char) key + after;
            cursorPosition++;
            return true;
        } else if (key == 8 && cursorPosition > 0) {
            String before = text.substring(0, cursorPosition - 1);
            String after = text.substring(cursorPosition);
            text = before + after;
            cursorPosition--;
            return true;
        } else if (key == com.cli.tui.input.KeyResolver.KEY_LEFT) {
            cursorPosition = Math.max(0, cursorPosition - 1);
            return true;
        } else if (key == com.cli.tui.input.KeyResolver.KEY_RIGHT) {
            cursorPosition = Math.min(text.length(), cursorPosition + 1);
            return true;
        }
        return false;
    }
}
