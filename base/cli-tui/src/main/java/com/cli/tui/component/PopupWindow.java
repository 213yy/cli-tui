package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyEvent;
import com.cli.tui.theme.ThemeColors;

/**
 * 可移动/可缩放的弹出窗口组件（类似 Windows 对话框，支持多窗口堆叠）
 * 每行 render 输出以 ANSI moveTo(col, row) 开头，便于 TuiApp.renderScreen() 识别为 overlay
 */
public class PopupWindow extends BaseComponent {

    private String title = "";
    private Component content;
    private boolean closeable = true;
    private boolean movable = true;
    private boolean resizable = true;
    private boolean minimized = false;
    private int zIndex = 0;

    public PopupWindow(String title, int width, int height) {
        super("PopupWindow", Math.max(width, 8), Math.max(height, 3));
        this.title = title != null ? title : "";
    }

    /** 设置窗口标题 */
    public void setTitle(String title) {
        this.title = title != null ? title : ""; markDirty();}

    /** 获取窗口标题 */
    public String getTitle() {
        return title;
    }

    /** 设置窗口内容组件 */
    public void setContent(Component content) {
        this.content = content; markDirty();}

    /** 获取窗口内容组件 */
    public Component getContent() {
        return content;
    }

    /** 设置是否可关闭 */
    public void setCloseable(boolean closeable) {
        this.closeable = closeable; markDirty();}

    /** 是否可关闭 */
    public boolean isCloseable() {
        return closeable;
    }

    /** 设置是否可移动 */
    public void setMovable(boolean movable) {
        this.movable = movable; markDirty();}

    /** 是否可移动 */
    public boolean isMovable() {
        return movable;
    }

    /** 设置是否可调整大小 */
    public void setResizable(boolean resizable) {
        this.resizable = resizable; markDirty();}

    /** 是否可调整大小 */
    public boolean isResizable() {
        return resizable;
    }

    /** 设置是否最小化 */
    public void setMinimized(boolean minimized) {
        this.minimized = minimized; markDirty();}

    /** 是否最小化 */
    public boolean isMinimized() {
        return minimized;
    }

    /** 设置 Z 轴层级 */
    public void setZIndex(int zIndex) {
        this.zIndex = zIndex; markDirty();}

    /** 获取 Z 轴层级 */
    public int getZIndex() {
        return zIndex;
    }

    /** 按增量移动窗口位置 */
    public void moveBy(int dx, int dy) {
        this.x += dx;
        this.y += dy;
        // 确保不跑到负坐标
        this.x = Math.max(0, this.x);
        this.y = Math.max(0, this.y);
    }

    /** 按增量调整窗口尺寸 */
    public void resizeBy(int dw, int dh) {
        this.width = Math.max(8, this.width + dw);
        this.height = Math.max(3, this.height + dh);
        // 同步调整内容组件尺寸
        if (content != null) {
            int contentW = Math.max(1, this.width - 2);
            int contentH = Math.max(1, this.height - 3);
            if (content instanceof BaseComponent bc) {
                bc.resize(contentW, contentH);
            }
        }
    }

    @Override
    protected String doRender() {
        output.setLength(0);

        if (minimized) {
            renderTitleBar(0, true);
            return output.toString();
        }

        // 高度分配：顶边(1) + 标题栏(1) + [分隔线(1)] + 内容区 + 底边(1)
        boolean hasDivider = height >= 5;
        int contentRows = Math.max(0, height - (hasDivider ? 4 : 3));

        // 第0行：顶部边框（内含标题和关闭按钮）
        renderTopBorder(0);

        // 第1行：标题栏（当 height >= 4 时；若 height == 3 则跳过，直接到底边）
        if (height >= 4) {
            renderTitleBar(1, false);
        }

        // 分隔线（当 height >= 5 时）
        if (hasDivider) {
            renderDivider(2);
        }

        // 内容区
        int contentStartRow = hasDivider ? 3 : 2;
        renderContent(contentStartRow, contentRows);

        // 底部边框
        int bottomRow = height - 1;
        renderBottomBorder(bottomRow);

        return output.toString();
    }

    /** 渲染顶部边框行（内嵌标题和关闭按钮） */
    private void renderTopBorder(int lineIndex) {
        int row = this.y + 1 + lineIndex;
        int col = this.x + 1;
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : "";
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : "";
        String reset = AnsiEscapes.RESET;

        output.append(AnsiEscapes.moveTo(col, row));

        // 内部可用宽度
        int innerW = width - 2;

        // 标题和关闭按钮
        String closeBtn = closeable ? "[X]" : "";
        int closeBtnDw = AnsiUtils.displayWidth(closeBtn);

        // 标题前导横线 "─ "
        String titlePrefix = "─ ";
        int prefixDw = AnsiUtils.displayWidth(titlePrefix);

        // 标题文本（限制长度）
        int maxTitleW = Math.max(0, innerW - prefixDw - closeBtnDw);
        String titleText = AnsiUtils.truncateToWidth(title, maxTitleW);
        int titleDw = AnsiUtils.displayWidth(titleText);

        // 填充横线
        int fillW = innerW - prefixDw - titleDw - closeBtnDw;
        String fill = fillW > 0 ? borderChars.hLine(fillW) : "";

        output.append(borderColor).append(borderChars.topLeft()).append(reset);
        output.append(borderColor).append(titlePrefix).append(reset);
        output.append(titleColor).append(AnsiEscapes.BOLD).append(titleText).append(reset);
        output.append(borderColor).append(fill).append(reset);
        if (closeable) {
            output.append(borderColor).append(closeBtn).append(reset);
        }
        output.append(borderColor).append(borderChars.topRight()).append(reset);
    }

    /** 渲染标题栏行（独立标题栏，height >= 4 时使用） */
    private void renderTitleBar(int lineIndex, boolean minimizedMode) {
        int row = this.y + 1 + lineIndex;
        int col = this.x + 1;
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : "";
        String titleColor = themeColors != null ? themeColors.titleFgAnsi() : "";
        String reset = AnsiEscapes.RESET;

        output.append(AnsiEscapes.moveTo(col, row));

        int innerW = width - 2;
        String closeBtn = closeable ? "[X]" : "";
        int closeBtnDw = AnsiUtils.displayWidth(closeBtn);

        String titleText = AnsiUtils.truncateToWidth(title, Math.max(0, innerW - closeBtnDw - 1));
        int titleDw = AnsiUtils.displayWidth(titleText);

        int padW = Math.max(0, innerW - titleDw - closeBtnDw);
        String padding = " ".repeat(padW);

        output.append(borderColor).append(borderChars.vertical()).append(reset);
        output.append(titleColor).append(AnsiEscapes.BOLD).append(titleText).append(reset);
        output.append(padding);
        if (closeable) {
            output.append(borderColor).append(closeBtn).append(reset);
        }
        output.append(borderColor).append(borderChars.vertical()).append(reset);
    }

    /** 渲染分隔线 */
    private void renderDivider(int lineIndex) {
        int row = this.y + 1 + lineIndex;
        int col = this.x + 1;
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : "";
        String reset = AnsiEscapes.RESET;

        output.append(AnsiEscapes.moveTo(col, row));
        output.append(borderColor)
            .append(borderChars.tRight())
            .append(borderChars.hLine(width - 2))
            .append(borderChars.tLeft())
            .append(reset);
    }

    /** 渲染内容区 */
    private void renderContent(int startLineIndex, int rows) {
        String contentRendered = "";
        if (content != null) {
            contentRendered = content.render();
        }
        String[] contentLines = contentRendered.isEmpty() ? new String[0] : contentRendered.split("\n", -1);

        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : "";
        String contentColor = themeColors != null ? themeColors.fgAnsi() : "";
        String reset = AnsiEscapes.RESET;
        int innerW = Math.max(0, width - 2);

        for (int i = 0; i < rows; i++) {
            int row = this.y + 1 + startLineIndex + i;
            int col = this.x + 1;
            output.append(AnsiEscapes.moveTo(col, row));
            output.append(borderColor).append(borderChars.vertical()).append(reset);

            String line = i < contentLines.length ? contentLines[i] : "";
            String padded = AnsiUtils.padRight(line, innerW);
            if (AnsiUtils.displayWidth(padded) > innerW) {
                padded = AnsiUtils.truncateToWidth(padded, innerW);
            }
            output.append(contentColor).append(padded).append(reset);
            output.append(borderColor).append(borderChars.vertical()).append(reset);
        }
    }

    /** 渲染底部边框 */
    private void renderBottomBorder(int lineIndex) {
        int row = this.y + 1 + lineIndex;
        int col = this.x + 1;
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : "";
        String reset = AnsiEscapes.RESET;

        output.append(AnsiEscapes.moveTo(col, row));
        output.append(borderColor)
            .append(borderChars.bottomLeft())
            .append(borderChars.hLine(width - 2))
            .append(borderChars.bottomRight())
            .append(reset);
    }

    @Override
    public boolean handleKey(int key) {
        // X 或 ESC：关闭窗口（如果可关闭）
        if (closeable && (key == 'x' || key == 'X' || key == KeyEvent.VK_ESCAPE)) {
            return true;
        }
        return false;
    }

    /** 应用主题颜色 */
    public PopupWindow theme(ThemeColors colors) {
        this.themeColors = colors;
        if (content instanceof BaseComponent bc) {
            bc.setTheme(colors);
        markDirty();

        }
        return this;
    }
}
