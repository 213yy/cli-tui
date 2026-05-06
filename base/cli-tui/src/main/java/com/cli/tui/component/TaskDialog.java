package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 任务对话框组件 - 类似 Windows TaskDialog 的现代富文本对话框
 *
 * <p>比基础 Dialog 更丰富，支持主标题、正文、命令链接、扩展信息和页脚。</p>
 */
public class TaskDialog extends BaseComponent {

    private String title = "";
    private String mainInstruction = "";
    private String content = "";
    private String footerText = "";
    private String expandedInfo = "";
    private boolean showExpanded = false;

    private final List<CommandLink> commandLinks = new ArrayList<>();
    private final List<String> buttons = new ArrayList<>();
    private int selectedIndex = 0;

    private Consumer<Integer> onSelect = null;
    private Consumer<Integer> onCancel = null;

    // 颜色缓存（由 theme() 设置）
    private String borderColor = "";
    private String accentColor = "";
    private String mutedColor = "";
    private String titleColor = "";
    private String highlightBg = "";
    private String highlightFg = "";

    public TaskDialog(String title, int width, int height) {
        super("TaskDialog", width, height);
        this.title = title;
    }

    // ========== 链式设置方法 ==========

    /** 设置主标题（大字/加粗） */
    public TaskDialog setMainInstruction(String mainInstruction) {
        this.mainInstruction = mainInstruction;
                markDirty();
        return this;
    }

    /** 设置正文说明 */
    public TaskDialog setContent(String content) {
        this.content = content;
                markDirty();
        return this;
    }

    /** 设置页脚文本 */
    public TaskDialog setFooter(String footer) {
        this.footerText = footer;
                markDirty();
        return this;
    }

    /** 添加命令链接 */
    public TaskDialog addCommandLink(String label, String description) {
        this.commandLinks.add(new CommandLink(label, description));
                markDirty();
        return this;
    }

    /** 添加普通按钮 */
    public TaskDialog addButton(String label) {
        this.buttons.add(label);
                markDirty();
        return this;
    }

    /** 设置扩展信息文本 */
    public TaskDialog setExpandedInfo(String info) {
        this.expandedInfo = info;
        return this;
    }

    /** 切换扩展信息展开/收起状态 */
    public TaskDialog toggleExpanded() {
        this.showExpanded = !this.showExpanded;
        return this;
    }

    /** 设置是否显示扩展区 */
    public TaskDialog setShowExpanded(boolean show) {
        this.showExpanded = show;
        return this;
    }

    /** 设置选中项回调 */
    public TaskDialog onSelect(Consumer<Integer> callback) {
        this.onSelect = callback;
        return this;
    }

    /** 设置取消回调 */
    public TaskDialog onCancel(Runnable callback) {
        this.onCancel = idx -> callback.run();
        return this;
    }

    /** 应用主题颜色 */
    public TaskDialog theme(ThemeColors colors) {
        if (colors != null) {
            this.themeColors = colors;
            this.borderColor = colors.borderFgAnsi();
            this.accentColor = colors.accentFgAnsi();
            this.mutedColor = colors.mutedFgAnsi();
            this.titleColor = colors.titleFgAnsi();
            this.highlightBg = colors.highlightBgAnsi();
            this.highlightFg = colors.highlightFgAnsi();
        markDirty();

        }
        return this;
    }

    /** 获取当前选中索引 */
    public int getSelectedIndex() {
        return selectedIndex;
    }

    /** 设置当前选中索引 */
    public void setSelectedIndex(int index) {
        int total = commandLinks.size() + buttons.size();
        if (total > 0) {
            this.selectedIndex = Math.max(0, Math.min(index, total - 1));
        markDirty();

        }
    }

    /** 获取可选项总数（CommandLink + Button） */
    public int getSelectableCount() {
        return commandLinks.size() + buttons.size();
    }

    // ========== 渲染 ==========

    @Override
    protected String doRender() {
        output.setLength(0);
        int innerW = Math.max(4, width - 2);

        // 顶部边框
        output.append(borderColor).append(borderChars.topLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.topRight())
            .append(RESET).append("\n");

        // 标题行（普通标题，较小）
        if (!title.isEmpty()) {
            renderLine(center(title, innerW), titleColor + AnsiEscapes.BOLD);
        }

        // 主标题（加粗、accent色）
        if (!mainInstruction.isEmpty()) {
            List<String> wrapped = wrapText(mainInstruction, innerW);
            for (String line : wrapped) {
                renderLine(padOrTruncate(line, innerW), accentColor + AnsiEscapes.BOLD);
            }
        }

        // 正文（自动换行）
        if (!content.isEmpty()) {
            List<String> wrapped = wrapText(content, innerW);
            for (String line : wrapped) {
                renderLine(padOrTruncate(line, innerW), null);
            }
        }

        // 分隔线
        if (!mainInstruction.isEmpty() || !content.isEmpty()) {
            renderSeparator(innerW);
        }

        // CommandLink 区域
        for (int i = 0; i < commandLinks.size(); i++) {
            CommandLink link = commandLinks.get(i);
            boolean isSelected = (i == selectedIndex);
            String prefix = isSelected ? "> " : "  ";
            String labelLine = prefix + link.label;
            String descPrefix = isSelected ? "    " : "    ";
            String descLine = descPrefix + link.description;

            if (isSelected) {
                // 选中项：加粗 + 高亮背景
                renderLine(padOrTruncate(labelLine, innerW), highlightBg + highlightFg + AnsiEscapes.BOLD);
                renderLine(padOrTruncate(descLine, innerW), highlightBg + highlightFg);
            } else {
                renderLine(padOrTruncate(labelLine, innerW), accentColor + AnsiEscapes.BOLD);
                renderLine(padOrTruncate(descLine, innerW), mutedColor);
            }
            // 选项间空一行（可选）
            if (i < commandLinks.size() - 1) {
                renderLine(" ", null);
            }
        }

        // 普通按钮区域
        if (!buttons.isEmpty()) {
            if (!commandLinks.isEmpty()) {
                renderSeparator(innerW);
            }
            renderButtons(innerW);
        }

        // 扩展区（如果展开）
        if (showExpanded && !expandedInfo.isEmpty()) {
            renderSeparator(innerW);
            List<String> wrapped = wrapText(expandedInfo, innerW);
            for (String line : wrapped) {
                renderLine(padOrTruncate(line, innerW), mutedColor);
            }
        }

        // 页脚（muted色，较小字体用 DIM 模拟）
        if (!footerText.isEmpty()) {
            renderSeparator(innerW);
            List<String> wrapped = wrapText(footerText, innerW);
            for (String line : wrapped) {
                renderLine(padOrTruncate(line, innerW), mutedColor + AnsiEscapes.DIM);
            }
        }

        // 底部边框
        output.append(borderColor).append(borderChars.bottomLeft())
            .append(borderChars.hLine(innerW)).append(borderChars.bottomRight())
            .append(RESET).append("\n");

        return output.toString();
    }

    /** 渲染一行内容，带左右边框 */
    private void renderLine(String text, String style) {
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        if (style != null && !style.isEmpty()) {
            output.append(style);
        }
        output.append(text);
        if (style != null && !style.isEmpty()) {
            output.append(RESET);
        }
        output.append(borderColor).append(borderChars.vertical()).append(RESET);
        output.append("\n");
    }

    /** 渲染分隔线 */
    private void renderSeparator(int innerW) {
        output.append(borderColor).append(borderChars.tRight())
            .append(borderChars.hLine(Math.max(0, innerW - 2))).append(borderChars.tLeft())
            .append(RESET).append("\n");
    }

    /** 渲染底部按钮区域 */
    private void renderButtons(int innerW) {
        if (buttons.isEmpty()) return;

        // 计算总宽度
        int totalWidth = 0;
        for (String btn : buttons) {
            totalWidth += btn.length() + 4; // [ label ]
        }
        totalWidth += Math.max(0, buttons.size() - 1) * 2; // 按钮间间隔

        int startPad = Math.max(0, (innerW - totalWidth) / 2);

        StringBuilder line = new StringBuilder();
        line.append(" ".repeat(startPad));

        int btnOffset = commandLinks.size(); // 按钮在 selectable 列表中的起始索引
        for (int i = 0; i < buttons.size(); i++) {
            boolean isSelected = (btnOffset + i == selectedIndex);
            String label = buttons.get(i);
            if (isSelected) {
                line.append("[").append(AnsiEscapes.BOLD).append(" ").append(label).append(" ").append(RESET).append("]");
            } else {
                line.append("[ ").append(label).append(" ]");
            }
            if (i < buttons.size() - 1) {
                line.append("  ");
            }
        }

        // 补齐到 innerW
        String padded = padOrTruncate(line.toString(), innerW);
        renderLine(padded, null);
    }

    /** 将字符串填充或截断到指定显示宽度 */
    private String padOrTruncate(String text, int targetWidth) {
        int dw = AnsiUtils.displayWidth(text);
        if (dw >= targetWidth) {
            return AnsiUtils.truncateToWidth(text, targetWidth);
        }
        return text + " ".repeat(targetWidth - dw);
    }

    /**
     * 自动换行：将长文本按最大宽度折成多行
     */
    private List<String> wrapText(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty() || maxWidth <= 0) {
            return lines;
        }

        // 先按已有换行符分割
        String[] paragraphs = text.split("\n", -1);
        for (String paragraph : paragraphs) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            // 按空格分词，尽量在词边界处换行
            StringBuilder current = new StringBuilder();
            String[] words = paragraph.split(" ");
            for (String word : words) {
                int currentWidth = AnsiUtils.displayWidth(current.toString());
                int wordWidth = AnsiUtils.displayWidth(word);
                if (currentWidth == 0) {
                    if (wordWidth > maxWidth) {
                        // 单词本身超长，强制截断
                        lines.addAll(forceWrap(word, maxWidth));
                    } else {
                        current.append(word);
                    }
                } else {
                    int nextWidth = currentWidth + 1 + wordWidth;
                    if (nextWidth > maxWidth) {
                        lines.add(current.toString());
                        current.setLength(0);
                        if (wordWidth > maxWidth) {
                            lines.addAll(forceWrap(word, maxWidth));
                        } else {
                            current.append(word);
                        }
                    } else {
                        current.append(" ").append(word);
                    }
                }
            }
            if (current.length() > 0) {
                lines.add(current.toString());
            }
        }
        return lines;
    }

    /** 强制截断超长单词 */
    private List<String> forceWrap(String word, int maxWidth) {
        List<String> result = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        int width = 0;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            int cw = (ch > 127 && com.cli.tui.core.UnicodeWidth.isWideChar(ch)) ? 2 : 1;
            if (width + cw > maxWidth) {
                result.add(sb.toString());
                sb.setLength(0);
                width = 0;
            }
            sb.append(ch);
            width += cw;
        }
        if (sb.length() > 0) {
            result.add(sb.toString());
        }
        return result;
    }

    // ========== 键盘事件 ==========

    @Override
    public boolean handleKey(int key) {
        int total = getSelectableCount();
        if (total == 0) return false;

        return switch (key) {
            case KeyResolver.KEY_UP -> {
                if (selectedIndex > 0) {
                    selectedIndex--;
                }
                yield true;
            }
            case KeyResolver.KEY_DOWN -> {
                if (selectedIndex < total - 1) {
                    selectedIndex++;
                }
                yield true;
            }
            case '\n', '\r' -> {
                if (onSelect != null) {
                    onSelect.accept(selectedIndex);
                }
                yield true;
            }
            case 27 -> { // ESC
                if (onCancel != null) {
                    onCancel.accept(selectedIndex);
                }
                yield true;
            }
            case 'e', 'E' -> {
                toggleExpanded();
                yield true;
            }
            default -> false;
        };
    }

    // ========== 内部类 ==========

    /**
     * 命令链接 - 带主标题和副标题说明的可选项
     */
    public static class CommandLink {
        private final String label;
        private final String description;

        public CommandLink(String label, String description) {
            this.label = label;
            this.description = description;
        }

        public String getLabel() {
            return label;
        }

        public String getDescription() {
            return description;
        }
    }
}
