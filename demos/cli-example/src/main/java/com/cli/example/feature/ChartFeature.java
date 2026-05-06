package com.cli.example.feature;

import com.cli.tui.component.ChartComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 图表功能 - 组合 ChartComponent 组件，支持多种图表类型
 */
public class ChartFeature extends FeatureAdapter {

    private final ChartComponent verticalChart;  // 纵向柱状图
    private final ChartComponent horizontalChart; // 横向柱状图
    private int selectedChart = 0;  // 0=纵向, 1=横向

    public ChartFeature() {
        super("Chart", "图表组件 - 数据可视化");

        // 创建纵向柱状图
        this.verticalChart = new ChartComponent(45, 12);
        this.verticalChart.title("Monthly Sales");
        this.verticalChart.chartType(ChartComponent.ChartType.VERTICAL_BAR);
        verticalChart.addDataPoint("Jan", 45);
        verticalChart.addDataPoint("Feb", 52);
        verticalChart.addDataPoint("Mar", 38);
        verticalChart.addDataPoint("Apr", 65);
        verticalChart.addDataPoint("May", 78);
        verticalChart.addDataPoint("Jun", 60);

        // 创建横向柱状图
        this.horizontalChart = new ChartComponent(45, 12);
        this.horizontalChart.title("Resource Usage (%)");
        this.horizontalChart.chartType(ChartComponent.ChartType.HORIZONTAL_BAR);
        horizontalChart.addDataPoint("CPU", 45);
        horizontalChart.addDataPoint("Memory", 67);
        horizontalChart.addDataPoint("Disk", 34);
        horizontalChart.addDataPoint("Network", 23);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题
        verticalChart.theme(colors);
        horizontalChart.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("ChartComponent 图表组件演示", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 图表选择指示器
        sb.append("  ");
        sb.append(selectedChart == 0 ? colors.accentFgAnsi() : colors.mutedFgAnsi());
        sb.append("[1] Vertical").append(com.cli.tui.core.AnsiEscapes.RESET).append("  ");
        sb.append(selectedChart == 1 ? colors.accentFgAnsi() : colors.mutedFgAnsi());
        sb.append("[2] Horizontal").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 根据选中显示对应图表
        ChartComponent currentChart = selectedChart == 0 ? verticalChart : horizontalChart;
        sb.append(currentChart.render()).append("\n\n");

        // 当前图表类型信息
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, width - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("当前: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(selectedChart == 0 ? "纵向柱状图 (Vertical Bar)" : "横向柱状图 (Horizontal Bar)").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[1/2] 切换图表类型  [R] 重置", width));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            reset();
            return;
        }
        if (key == '1') {
            selectedChart = 0;
        } else if (key == '2') {
            selectedChart = 1;
        }
    }

    @Override
    public void reset() {
        selectedChart = 0;
    }
}