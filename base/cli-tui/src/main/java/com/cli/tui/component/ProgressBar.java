package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;

/**
 * 进度条组件
 */
public class ProgressBar extends BaseComponent {

    public enum Style { ASCII, BLOCK, DOTS }

    private String label = "";
    private String title = "";
    private int value = 0;  // 0-100
    private Style style = Style.ASCII;
    private String usedText;
    private String freeText;

    public ProgressBar(int width, String title, Style style) {
        super(null, width, 1);
        this.title = title;
        this.style = style;
        initChars();
    }

    private void initChars() {
        // 检测是否强制使用 ASCII
        String forceAscii = System.getProperty("cli.tui.forceAscii", "false");
        boolean useAscii = "true".equalsIgnoreCase(forceAscii);

        // JLine dumb terminal 不支持 Unicode
        if (!useAscii && System.getProperty("jline.terminal", "").contains("dumb")) {
            useAscii = true;
        }

        // Windows cmd.exe 默认不支持某些 Unicode 块字符
        // 检测 Windows 非 UTF-8 环境
        if (!useAscii) {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                // 检查是否设置了 UTF-8 代码页 (65001)
                String encoding = System.getProperty("file.encoding", "");
                if (!encoding.toLowerCase().contains("utf-8") &&
                    !encoding.toLowerCase().contains("utf8")) {
                    useAscii = true;
                }
            }
        }

        if (useAscii) {
            this.usedText = "#";
            this.freeText = "-";
        } else {
            this.usedText = "█";
            this.freeText = "░";
        }
    }

    public ProgressBar setLabel(String label) {
        this.label = label;
                markDirty();
        return this;
    }

    public ProgressBar setValue(int value) {
        this.value = Math.max(0, Math.min(100, value));
                markDirty();
        return this;
    }

    public ProgressBar setUsedText(String usedText) {
        this.usedText = usedText;
                markDirty();
        return this;
    }

    public ProgressBar setFreeText(String freeText) {
        this.freeText = freeText;
                markDirty();
        return this;
    }

    /** 设置主题颜色 */
    public ProgressBar theme(com.cli.tui.theme.ThemeColors colors) {
        if (colors != null) {
            this.usedColor = colors.accentFgAnsi();
            this.freeColor = colors.mutedFgAnsi();
        markDirty();

        }
        return this;
    }

    private String usedColor = AnsiEscapes.fg256(255, 140, 66);
    private String freeColor = AnsiEscapes.fg256(85, 85, 85);

    @Override
    protected String doRender() {
        output.setLength(0);

        // 标签
        if (!label.isEmpty()) {
            output.append(label).append(" ");
        }

        // 百分比数字
        output.append(String.format("%3d%% ", value));

        // 进度条边框
        output.append("[");

        int barWidth = width - 10;
        int filled = (int) ((value / 100.0) * barWidth);
        int empty = barWidth - filled;

        // 已使用部分
        output.append(usedColor);
        for (int i = 0; i < filled; i++) {
            output.append(usedText);
        }

        // 空闲部分
        output.append(freeColor);
        for (int i = 0; i < empty; i++) {
            output.append(freeText);
        }

        output.append(AnsiEscapes.RESET);
        output.append("]");

        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;  // 进度条不响应键盘事件
    }
}
