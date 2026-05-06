package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 可编辑下拉框组件（类似 Windows ComboBox）
 * 既可以从列表选择，也可以直接输入文本
 */
public class ComboBox extends BaseComponent {

    private final List<String> items = new ArrayList<>();
    private int selectedIndex = -1;
    private String inputText = "";
    private boolean expanded = false;
    private int cursorPos = 0;
    private ThemeColors themeColors;

    public ComboBox() {
        super("ComboBox", 25, 1);
    }

    /** 添加选项（支持可变参数） */
    public ComboBox addItem(String... items) {
        this.items.addAll(Arrays.asList(items));
        return this;
    }

    /** 设置输入文本 */
    public ComboBox setInputText(String text) {
        this.inputText = text != null ? text : "";
        this.cursorPos = Math.min(cursorPos, this.inputText.length());
        return this;
    }

    /** 获取当前值：展开状态下若选中了列表项则返回该项，否则返回输入文本 */
    public String getSelectedValue() {
        if (expanded && selectedIndex >= 0 && selectedIndex < items.size()) {
            return items.get(selectedIndex);
        }
        return inputText;
    }

    /** 设置展开/收起状态 */
    public ComboBox setExpanded(boolean expanded) {
        this.expanded = expanded;
                markDirty();
        return this;
    }

    /** 判断是否处于展开状态 */
    public boolean isExpanded() {
        return expanded;
    }

    /** 设置主题颜色（链式调用） */
    public ComboBox theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String textColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String mutedColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
        String reset = AnsiEscapes.RESET;

        int innerW = width - 2;
        String displayText = inputText.isEmpty() ? " " : inputText;

        if (!expanded) {
            // 收起状态：单行带边框，显示输入文本和 ▼
            renderCollapsed(borderColor, textColor, mutedColor, reset, innerW, displayText);
        } else {
            // 展开状态：输入框 + 分隔线 + 下拉列表（最多5项）
            renderExpanded(borderColor, textColor, mutedColor, reset, innerW, displayText);
        }

        return output.toString();
    }

    /** 渲染收起状态 */
    private void renderCollapsed(String borderColor, String textColor, String mutedColor, String reset,
                                 int innerW, String displayText) {
        output.append(borderColor).append(borderChars.topLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.topRight())
            .append(reset).append("\n");
        output.append(borderColor).append(borderChars.vertical())
            .append(reset).append(" ");

        String inputRendered = renderInputWithCursor(displayText, cursorPos, Math.max(0, innerW - 3));
        output.append(textColor).append(inputRendered).append(reset);
        int renderedWidth = AnsiUtils.displayWidth(inputRendered);
        int pad = Math.max(0, innerW - renderedWidth - 3);
        if (pad > 0) {
            output.append(" ".repeat(pad));
        }

        output.append(mutedColor).append("▼").append(reset);
        output.append(" ").append(borderColor).append(borderChars.vertical())
            .append(reset).append("\n");
        output.append(borderColor).append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.bottomRight())
            .append(reset);
    }

    /** 渲染展开状态 */
    private void renderExpanded(String borderColor, String textColor, String mutedColor, String reset,
                                int innerW, String displayText) {
        output.append(borderColor).append(borderChars.topLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.topRight())
            .append(reset).append("\n");
        output.append(borderColor).append(borderChars.vertical())
            .append(reset).append(" ");

        String inputRendered = renderInputWithCursor(displayText, cursorPos, Math.max(0, innerW - 3));
        output.append(textColor).append(inputRendered).append(reset);
        int renderedWidth = AnsiUtils.displayWidth(inputRendered);
        int pad = Math.max(0, innerW - renderedWidth - 3);
        if (pad > 0) {
            output.append(" ".repeat(pad));
        }

        output.append(mutedColor).append("▲").append(reset);
        output.append(" ").append(borderColor).append(borderChars.vertical())
            .append(reset).append("\n");
        output.append(borderColor).append(borderChars.tRight())
            .append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft())
            .append(reset).append("\n");

        int visibleCount = Math.min(items.size(), 5);
        int maxItemLen = Math.max(0, innerW - 4);

        for (int i = 0; i < visibleCount; i++) {
            String item = items.get(i);
            int itemDisplayWidth = AnsiUtils.displayWidth(item);
            if (itemDisplayWidth > maxItemLen) {
                item = AnsiUtils.truncateToWidth(item, Math.max(0, maxItemLen - 3)) + "...";
                itemDisplayWidth = AnsiUtils.displayWidth(item);
            }
            int itemPad = Math.max(0, maxItemLen - itemDisplayWidth);

            output.append(borderColor).append(borderChars.vertical())
                .append(reset).append(" ");

            if (i == selectedIndex) {
                String highlightBg = themeColors != null
                    ? themeColors.highlightBgAnsi() : AnsiEscapes.BG_BLUE;
                String highlightFg = themeColors != null
                    ? themeColors.highlightFgBoldAnsi() : AnsiEscapes.BOLD + AnsiEscapes.WHITE;
                output.append(highlightBg).append(highlightFg);
                output.append(">");
                output.append(" ").append(item);
                if (itemPad > 0) {
                    output.append(" ".repeat(itemPad));
                }
                output.append(reset);
            } else {
                output.append("  ").append(item);
                if (itemPad > 0) {
                    output.append(" ".repeat(itemPad));
                }
            }

            output.append(" ").append(borderColor).append(borderChars.vertical())
                .append(reset).append("\n");
        }

        output.append(borderColor).append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.bottomRight())
            .append(reset);
    }

    /** 渲染带光标的输入文本 */
    private String renderInputWithCursor(String text, int cursorPos, int maxWidth) {
        if (text == null) {
            text = "";
        }
        String display = AnsiUtils.truncateToWidth(text, maxWidth);
        int len = display.length();
        if (cursorPos > len) {
            cursorPos = len;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < display.length(); i++) {
            if (i == cursorPos) {
                sb.append(AnsiEscapes.REVERSE).append(display.charAt(i)).append(AnsiEscapes.RESET);
            } else {
                sb.append(display.charAt(i));
            }
        }
        if (cursorPos == display.length() && cursorPos < maxWidth) {
            sb.append(AnsiEscapes.REVERSE).append(" ").append(AnsiEscapes.RESET);
        }
        return sb.toString();
    }

    @Override
    public boolean handleKey(int key) {
        // ESC：收起但不确认
        if (key == 27) {
            expanded = false;
            return true;
        }

        // Enter：确认选择并收起
        if (key == '\n' || key == '\r') {
            if (expanded && selectedIndex >= 0 && selectedIndex < items.size()) {
                inputText = items.get(selectedIndex);
                cursorPos = inputText.length();
            }
            expanded = false;
            return true;
        }

        // ↑：展开状态下向上移动选择
        if (key == KeyResolver.KEY_UP) {
            if (expanded && selectedIndex > 0) {
                selectedIndex--;
            }
            return true;
        }

        // ↓：未展开时展开列表；已展开时向下移动选择
        if (key == KeyResolver.KEY_DOWN) {
            if (!expanded) {
                expanded = true;
                if (selectedIndex < 0 && !items.isEmpty()) {
                    selectedIndex = 0;
                    markDirty();
                }
            } else {
                if (selectedIndex < items.size() - 1) {
                    selectedIndex++;
                }
            }
            return true;
        }

        // Backspace：删除光标前字符
        if (key == 127 || key == 8) {
            if (cursorPos > 0) {
                String before = inputText.substring(0, cursorPos - 1);
                String after = inputText.substring(cursorPos);
                inputText = before + after;
                cursorPos--;
            }
            return true;
        }

        // 可打印字符：直接输入到 inputText
        if (key >= 32 && key < 127) {
            String before = inputText.substring(0, cursorPos);
            String after = inputText.substring(cursorPos);
            inputText = before + (char) key + after;
            cursorPos++;
            return true;
        }

        return false;
    }
}
