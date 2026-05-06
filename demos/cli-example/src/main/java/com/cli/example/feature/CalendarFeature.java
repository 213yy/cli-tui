package com.cli.example.feature;

import com.cli.tui.component.CalendarComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.HashMap;
import java.util.Map;

/**
 * 日历功能 - 日期选择（大/小/超大三种尺寸）
 */
public class CalendarFeature extends FeatureAdapter {

    private final CalendarComponent largeCalendar;
    private final CalendarComponent smallCalendar;
    private final CalendarComponent xlCalendar;
    private int selectedCalendar = 0; // 0=大号, 1=紧凑, 2=超大

    public CalendarFeature() {
        super("Calendar", "日历 - 日期选择");

        this.largeCalendar = new CalendarComponent();
        largeCalendar.setDate(2024, 1);

        this.smallCalendar = new CalendarComponent();
        smallCalendar.setDate(2024, 1);

        // 超大号日历：带农历/节气
        this.xlCalendar = new CalendarComponent();
        xlCalendar.setDate(2024, 1);
        xlCalendar.setDetailMode(true);
        Map<Integer, String> lunar = new HashMap<>();
        lunar.put(1, "冬月二十");
        lunar.put(6, "小寒");
        lunar.put(11, "腊月初一");
        lunar.put(20, "大寒");
        lunar.put(21, "腊月十一");
        lunar.put(31, "腊月廿一");
        xlCalendar.setLunarInfo(lunar);
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        largeCalendar.theme(colors);
        smallCalendar.theme(colors);
        xlCalendar.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("CalendarComponent 日历组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 大号和紧凑日历并排放置
        int largeW = Math.min(28, (width - 4) / 2);
        int smallW = Math.min(24, width - 4 - largeW);
        largeCalendar.resize(largeW, largeCalendar.getHeight());
        smallCalendar.resize(smallW, smallCalendar.getHeight());

        // 构造左侧：标签 + 日历
        String largeLabel = colors.accentFgAnsi() + "大号日历 (" + largeW + "列)"
                + (selectedCalendar == 0 ? " [选中]" : "") + com.cli.tui.core.AnsiEscapes.RESET;
        String largeRender = largeLabel + "\n" + renderCalendar(largeCalendar, selectedCalendar == 0);

        // 构造右侧：标签 + 日历
        String smallLabel = colors.accentFgAnsi() + "紧凑日历 (" + smallW + "列)"
                + (selectedCalendar == 1 ? " [选中]" : "") + com.cli.tui.core.AnsiEscapes.RESET;
        String smallRender = smallLabel + "\n" + renderCalendar(smallCalendar, selectedCalendar == 1);

        // 逐行交错渲染
        String[] largeLines = largeRender.split("\n");
        String[] smallLines = smallRender.split("\n");
        int maxLines = Math.max(largeLines.length, smallLines.length);
        int colWidth = largeW + 4; // 左列总宽 = 日历宽 + 间距

        for (int i = 0; i < maxLines; i++) {
            String ll = i < largeLines.length ? largeLines[i] : "";
            String sl = i < smallLines.length ? smallLines[i] : "";
            int llW = com.cli.tui.core.AnsiUtils.displayWidth(ll);
            int pad = Math.max(2, colWidth - llW);
            sb.append(ll).append(" ".repeat(pad)).append(sl).append("\n");
        }

        sb.append("\n");

        // 超大号日历
        sb.append(colors.accentFgAnsi()).append("超大号日历 (60列 + 农历/节气)");
        if (selectedCalendar == 2) sb.append(" [选中]");
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");
        xlCalendar.resize(Math.min(60, width), xlCalendar.getHeight());
        if (selectedCalendar == 2) sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
        sb.append(xlCalendar.render());
        if (selectedCalendar == 2) sb.append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[Tab] 切换日历  [←/→] 移动日期(跨月)  [↑/↓] 移动一周  [PgUp/PgDn] 切换年份  [N/P] 切换月份", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    /**
     * 渲染日历，如果选中则加 REVERSE 高亮
     */
    private String renderCalendar(CalendarComponent cal, boolean selected) {
        if (selected) {
            return com.cli.tui.core.AnsiEscapes.REVERSE + cal.render() + com.cli.tui.core.AnsiEscapes.RESET;
        }
        return cal.render();
    }

    @Override
    public void handleKey(int key) {
        if (key == '\t') { // Tab 切换
            selectedCalendar = (selectedCalendar + 1) % 3;
            return;
        }
        // N/P 切换月份（所有日历通用）
        if (key == 'n' || key == 'N') {
            advanceMonth(getActiveCalendar(), 1);
            return;
        }
        if (key == 'p' || key == 'P') {
            advanceMonth(getActiveCalendar(), -1);
            return;
        }
        // 方向键传给当前日历
        getActiveCalendar().handleKey(key);
    }

    private CalendarComponent getActiveCalendar() {
        return switch (selectedCalendar) {
            case 0 -> largeCalendar;
            case 1 -> smallCalendar;
            default -> xlCalendar;
        };
    }

    private void advanceMonth(CalendarComponent cal, int delta) {
        java.time.YearMonth ym = java.time.YearMonth.of(cal.getYear(), cal.getMonth()).plusMonths(delta);
        cal.setDate(ym.getYear(), ym.getMonthValue());
    }

    @Override
    public void reset() {
        largeCalendar.setDate(2024, 1);
        smallCalendar.setDate(2024, 1);
        xlCalendar.setDate(2024, 1);
        selectedCalendar = 0;
    }
}
