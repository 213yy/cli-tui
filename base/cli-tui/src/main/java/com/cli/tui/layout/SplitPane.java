package com.cli.tui.layout;

import com.cli.tui.component.BaseComponent;
import com.cli.tui.component.Component;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 左右分栏布局组件
 * 支持 3:7 等任意比例，中间竖线分隔
 * layout() 时自动 resize 子组件
 * render() 返回拼接后的字符串
 */
public class SplitPane extends BaseComponent {

    private double leftRatio;  // 左侧占比，如 0.3 表示 30%
    private Component leftComp;
    private Component rightComp;
    private String dividerColor = "";
    private int leftWidth = 0;
    private int rightWidth = 0;

    /**
     * @param leftRatio 左侧占比（0.0-1.0），如 0.3 表示 3:7
     * @param width 总宽度
     * @param height 总高度
     */
    public SplitPane(double leftRatio, int width, int height) {
        super("SplitPane", width, height);
        this.leftRatio = leftRatio;
    }

    public SplitPane setLeft(Component comp) {
        this.leftComp = comp;
        return this;
    }

    public SplitPane setRight(Component comp) {
        this.rightComp = comp;
        return this;
    }

    public SplitPane dividerColor(String ansi) {
        this.dividerColor = ansi;
        return this;
    }

    /** 使用 ThemeColors 设置分隔线颜色 */
    public SplitPane theme(ThemeColors colors) {
        this.dividerColor = colors.borderFgAnsi();
        if (leftComp instanceof BaseComponent lc) lc.setTheme(colors);
        if (rightComp instanceof BaseComponent rc) rc.setTheme(colors);
        return this;
    }

    /** 计算布局：分配左右宽度和高度 */
    public void layout() {
        // 1 列给分隔线
        int contentWidth = width - 1;
        leftWidth = (int) (contentWidth * leftRatio);
        rightWidth = contentWidth - leftWidth;

        // 自动 resize 子组件
        if (leftComp instanceof BaseComponent lc) {
            lc.resize(leftWidth, height);
        }
        if (rightComp instanceof BaseComponent rc) {
            rc.resize(rightWidth, height);
        }
    }

    @Override
    protected String doRender() {
        if (leftComp == null && rightComp == null) return "";

        // 先 layout 确保尺寸正确
        layout();

        StringBuilder sb = new StringBuilder();
        String div = dividerColor.isEmpty() ? String.valueOf(borderChars.vertical()) : dividerColor + String.valueOf(borderChars.vertical()) + AnsiEscapes.RESET;

        // 逐行拼接左右内容
        String leftRender = leftComp != null ? leftComp.render() : "";
        String rightRender = rightComp != null ? rightComp.render() : "";

        String[] leftLines = leftRender.split("\n", -1);
        String[] rightLines = rightRender.split("\n", -1);

        int maxLines = Math.max(leftLines.length, rightLines.length);
        // 限制为 height 行
        maxLines = Math.min(maxLines, height);

        for (int i = 0; i < maxLines; i++) {
            String leftLine = i < leftLines.length ? leftLines[i] : "";
            String rightLine = i < rightLines.length ? rightLines[i] : "";

            // 左侧填充到 leftWidth
            sb.append(AnsiUtils.padRight(leftLine, leftWidth));
            // 分隔线
            sb.append(div);
            // 右侧填充到 rightWidth
            sb.append(AnsiUtils.padRight(rightLine, rightWidth));

            if (i < maxLines - 1) {
                sb.append("\n");
            }
        }

        return sb.toString();
    }

    @Override
    public boolean handleKey(int key) {
        // 委托给有焦点的子组件
        if (leftComp != null && leftComp.isFocused()) {
            return leftComp.handleKey(key);
        }
        if (rightComp != null && rightComp.isFocused()) {
            return rightComp.handleKey(key);
        }
        return false;
    }

    public int getLeftWidth() {
        return leftWidth;
    }

    public int getRightWidth() {
        return rightWidth;
    }
}
