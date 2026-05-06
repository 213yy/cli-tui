package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 图表组件 - 支持纵向柱状图和横向柱状图
 */
public class ChartComponent extends BaseComponent {

    public enum ChartType { VERTICAL_BAR, HORIZONTAL_BAR, LINE }

    private String title = "";
    private ChartType chartType = ChartType.VERTICAL_BAR;
    private final List<DataPoint> dataPoints = new ArrayList<>();
    private int maxValue = 100;
    private String barColor;
    private String lineColor;

    public ChartComponent(int width, int height) {
        super(null, width, height);
        this.barColor = AnsiEscapes.fg256(255, 140, 66);
        this.lineColor = AnsiEscapes.fg256(66, 165, 245);
    }

    public ChartComponent title(String title) {
        this.title = title;
        return this;
    }

    public ChartComponent chartType(ChartType type) {
        this.chartType = type;
        return this;
    }

    public ChartComponent addDataPoint(String label, int value) {
        dataPoints.add(new DataPoint(label, value));
        if (value > maxValue) maxValue = value;
                markDirty();
        return this;
    }

    /** 使用 ThemeColors 设置颜色 */
    public ChartComponent theme(ThemeColors colors) {
        if (colors != null) {
            this.barColor = colors.accentFgAnsi();
            this.lineColor = colors.infoFgAnsi();
        markDirty();

        }
        return this;
    }

    @Override
    protected String doRender() {
        return switch (chartType) {
            case VERTICAL_BAR -> renderVerticalBar();
            case HORIZONTAL_BAR -> renderHorizontalBar();
            case LINE -> renderLine();
        };
    }

    /** 纵向柱状图 */
    private String renderVerticalBar() {
        output.setLength(0);

        int dataCount = dataPoints.size();
        if (dataCount == 0) {
            return renderEmptyState();
        }

        int innerW = width - 2;
        String borderC = barColor;
        String gridC = AnsiEscapes.fg256(85, 85, 85);

        int chartHeight = height - 4 - (title.isEmpty() ? 0 : 1);
        int labelW = 5; // "%4d " 占5列
        int plotW = Math.max(1, innerW - labelW - 1); // 图表区宽度

        // 顶边框
        output.append(borderC).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标题行
        if (!title.isEmpty()) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(AnsiEscapes.BOLD).append(center(title, innerW)).append(AnsiEscapes.RESET);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 绘制图表
        for (int row = chartHeight - 1; row >= 0; row--) {
            int yValue = (int) ((row / (double) (chartHeight - 1)) * maxValue);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(String.format("%4d ", yValue));
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            for (int col = 0; col < plotW; col++) {
                int dataIdx = Math.min(dataCount - 1, col * dataCount / Math.max(1, plotW));
                DataPoint point = dataPoints.get(dataIdx);
                int barHeight = (int) ((point.value / (double) maxValue) * chartHeight);

                if (barHeight > row) {
                    output.append(barColor).append("█").append(AnsiEscapes.RESET);
                } else if (row == 0) {
                    output.append(gridC).append(borderChars.horizontal()).append(AnsiEscapes.RESET);
                } else {
                    output.append(" ");
                }
            }
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // X轴分隔线
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append("     ");
        output.append(borderC).append(borderChars.cross()).append(AnsiEscapes.RESET);
        output.append(borderChars.hLine(plotW));
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // X轴标签
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append("     ");
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        int labelSpacing = Math.max(1, plotW / dataCount);
        int pos = 0;
        for (int col = 0; col < dataCount; col++) {
            String label = dataPoints.get(col).label;
            if (label.length() > labelSpacing) {
                label = label.substring(0, labelSpacing);
            }
            output.append(label);
            pos += label.length();
            int gap = labelSpacing - label.length();
            if (gap > 0 && col < dataCount - 1) {
                output.append(" ".repeat(gap));
                pos += gap;
            }
        }
        if (pos < plotW) {
            output.append(" ".repeat(plotW - pos));
        }
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 底边框
        output.append(borderC).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    /** 横向柱状图 */
    private String renderHorizontalBar() {
        output.setLength(0);

        int dataCount = dataPoints.size();
        if (dataCount == 0) {
            return renderEmptyState();
        }

        int innerW = width - 2;
        String borderC = barColor;
        String gridC = AnsiEscapes.fg256(85, 85, 85);

        int labelW = 6;
        int valueW = 4;
        int barMaxWidth = innerW - labelW - valueW - 2; // 留出标签和数值空间

        // 顶边框
        output.append(borderC).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标题行
        if (!title.isEmpty()) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(AnsiEscapes.BOLD).append(center(title, innerW)).append(AnsiEscapes.RESET);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 绘制横向条形
        for (int i = 0; i < dataCount; i++) {
            DataPoint point = dataPoints.get(i);

            // 标签
            String label = point.label;
            if (label.length() > 6) {
                label = label.substring(0, 6);
            }
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(String.format("%-6s", label)).append(" ");

            // 条形
            int barWidth = (int) ((point.value / (double) maxValue) * barMaxWidth);
            output.append(barColor);
            for (int j = 0; j < barWidth; j++) {
                output.append("█");
            }
            output.append(AnsiEscapes.RESET);

            // 填充空格到条形区域结束
            for (int j = barWidth; j < barMaxWidth; j++) {
                output.append(" ");
            }

            // 数值（固定宽度）
            output.append(" ").append(gridC).append(String.format("%3d%%", point.value)).append(AnsiEscapes.RESET);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append("\n");
        }

        // 底边框
        output.append(borderC).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    /** 折线图 */
    private String renderLine() {
        output.setLength(0);

        int dataCount = dataPoints.size();
        if (dataCount == 0) {
            return renderEmptyState();
        }

        int innerW = width - 2;
        String borderC = barColor;
        String gridC = AnsiEscapes.fg256(85, 85, 85);

        int chartHeight = height - 4 - (title.isEmpty() ? 0 : 1);
        int labelW = 5; // "%4d " 占5列
        int plotW = Math.max(1, innerW - labelW - 1); // 图表区宽度

        // 顶边框
        output.append(borderC).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标题行
        if (!title.isEmpty()) {
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(AnsiEscapes.BOLD).append(center(title, innerW)).append(AnsiEscapes.RESET);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // 绘制图表
        for (int row = chartHeight - 1; row >= 0; row--) {
            int yValue = (int) ((row / (double) (chartHeight - 1)) * maxValue);
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(String.format("%4d ", yValue));
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);

            for (int col = 0; col < plotW; col++) {
                int dataIdx = Math.min(dataCount - 1, col * dataCount / Math.max(1, plotW));
                DataPoint point = dataPoints.get(dataIdx);
                int pointRow = (int) ((point.value / (double) maxValue) * (chartHeight - 1));

                if (row == chartHeight - 1 - pointRow) {
                    output.append(lineColor).append("●").append(AnsiEscapes.RESET);
                } else if (row == 0) {
                    output.append(gridC).append(borderChars.horizontal()).append(AnsiEscapes.RESET);
                } else {
                    output.append(" ");
                }
            }
            output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        }

        // X轴分隔线
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append("     ");
        output.append(borderC).append(borderChars.cross()).append(AnsiEscapes.RESET);
        output.append(borderChars.hLine(plotW));
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // X轴标签
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append("     ");
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        int labelSpacing = Math.max(1, plotW / dataCount);
        int pos = 0;
        for (int col = 0; col < dataCount; col++) {
            String label = dataPoints.get(col).label;
            if (label.length() > labelSpacing) {
                label = label.substring(0, labelSpacing);
            }
            output.append(label);
            pos += label.length();
            int gap = labelSpacing - label.length();
            if (gap > 0 && col < dataCount - 1) {
                output.append(" ".repeat(gap));
                pos += gap;
            }
        }
        if (pos < plotW) {
            output.append(" ".repeat(plotW - pos));
        }
        output.append(borderC).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 底边框
        output.append(borderC).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);

        return output.toString();
    }

    private String renderEmptyState() {
        output.setLength(0);
        output.append(barColor).append(borderChars.topLeft()).append(borderChars.hLine(width - 2)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");
        output.append(barColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(center("No Data", width - 2));
        output.append(barColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
        output.append(barColor).append(borderChars.bottomLeft()).append(borderChars.hLine(width - 2)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return false;
    }

    private static class DataPoint {
        String label;
        int value;

        DataPoint(String label, int value) {
            this.label = label;
            this.value = value;
        }
    }
}