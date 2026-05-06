package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

/**
 * 日历组件
 */
public class CalendarComponent extends BaseComponent {

    private int year;
    private int month;
    private int selectedDay = 1;
    private ThemeColors themeColors;
    private boolean detailMode = false;
    private java.util.Map<Integer, String> lunarInfo = new java.util.HashMap<>();

    public CalendarComponent() {
        super("Calendar", 26, 8);
        java.time.LocalDate now = java.time.LocalDate.now();
        this.year = now.getYear();
        this.month = now.getMonthValue();
    }

    public CalendarComponent setDate(int year, int month) {
        this.year = year;
        this.month = month;
        return this;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public CalendarComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    public CalendarComponent setDetailMode(boolean detail) {
        this.detailMode = detail;
        return this;
    }

    public CalendarComponent setLunarInfo(java.util.Map<Integer, String> info) {
        this.lunarInfo = info != null ? info : new java.util.HashMap<>();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String borderColor = themeColors != null ? themeColors.borderFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String headerColor = themeColors != null ? themeColors.titleFgAnsi() : AnsiEscapes.fg256(255, 140, 66);
        String dayColor = themeColors != null ? themeColors.fgAnsi() : AnsiEscapes.fg256(255, 255, 255);
        String todayColor = themeColors != null ? themeColors.accentFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        String selectedColor = themeColors != null ? themeColors.highlightBgAnsi() : AnsiEscapes.bg256(255, 140, 66) + AnsiEscapes.fg256(0, 0, 0);

        java.time.LocalDate today = java.time.LocalDate.now();
        java.time.YearMonth ym = java.time.YearMonth.of(year, month);
        int daysInMonth = ym.lengthOfMonth();
        int firstDayOfWeek = java.time.DayOfWeek.from(ym.atDay(1)).getValue() % 7;

        int innerW = width - 2;

        // 模式选择：大(3字符)、紧凑(2字符+gap)、超大(4字符+)
        int cellW;
        int gap;
        if (width >= 50) {
            cellW = 6;
            gap = 2;
        } else if (width >= 28) {
            cellW = 3;
            gap = 0;
        } else {
            cellW = 2;
            gap = Math.max(1, (innerW - 7 * 2) / 8);
        }

        int contentW = 7 * cellW + 6 * gap;
        int totalPad = Math.max(0, innerW - contentW);
        int leftPad = totalPad / 2;
        int rightPad = totalPad - leftPad;

        output.append(borderColor).append(borderChars.topLeft()).append(borderChars.hLine(innerW)).append(borderChars.topRight()).append(AnsiEscapes.RESET).append("\n");

        // 标题行居中
        String headerText = String.format("%4d-%02d", year, month);
        int headerTextW = headerText.length();
        int hPad = Math.max(0, innerW - headerTextW);
        int hLeft = hPad / 2;
        int hRight = hPad - hLeft;
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(" ".repeat(hLeft));
        output.append(headerColor).append(headerText).append(AnsiEscapes.RESET);
        output.append(" ".repeat(hRight));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 年月标题与星期之间的空行
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(" ".repeat(innerW));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 星期标题行（超大号用3字母，其他用2字母）
        String[] dayNames;
        if (width >= 50) {
            dayNames = new String[]{"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        } else {
            dayNames = new String[]{"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        }
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
        output.append(" ".repeat(leftPad));
        for (int j = 0; j < 7; j++) {
            String dn = dayNames[j];
            int dnPad = Math.max(0, cellW - dn.length());
            // 左对齐：星期名靠左，右侧补空格
            output.append(dayColor).append(dn).append(" ".repeat(dnPad)).append(AnsiEscapes.RESET);
            if (j < 6) output.append(" ".repeat(gap));
        }
        output.append(" ".repeat(rightPad));
        output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

        // 日期行
        int day = 1;
        for (int i = 0; i < 6; i++) {
            // 第一行：日期数字
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
            output.append(" ".repeat(leftPad));
            int dayStart = day;
            for (int j = 0; j < 7; j++) {
                if (i == 0 && j < firstDayOfWeek) {
                    output.append(" ".repeat(cellW));
                } else if (day > daysInMonth) {
                    output.append(" ".repeat(cellW));
                } else {
                    boolean isToday = (day == today.getDayOfMonth() && month == today.getMonthValue() && year == today.getYear());
                    boolean isSelected = (day == selectedDay);
                    String dayStr = String.format("%2d", day);
                    // 左对齐：日期数字靠左，右侧补空格
                    int dPad = Math.max(0, cellW - 2);
                    if (isSelected) {
                        output.append(selectedColor).append(dayStr).append(AnsiEscapes.RESET).append(" ".repeat(dPad));
                    } else if (isToday) {
                        output.append(todayColor).append(dayStr).append(AnsiEscapes.RESET).append(" ".repeat(dPad));
                    } else {
                        output.append(dayColor).append(dayStr).append(AnsiEscapes.RESET).append(" ".repeat(dPad));
                    }
                    day++;
                }
                if (j < 6) output.append(" ".repeat(gap));
            }
            output.append(" ".repeat(rightPad));
            output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");

            // 详细模式：第二行显示农历/节气
            if (detailMode && cellW >= 5) {
                output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET);
                output.append(" ".repeat(leftPad));
                int d = dayStart;
                for (int j = 0; j < 7; j++) {
                    if (i == 0 && j < firstDayOfWeek) {
                        output.append(" ".repeat(cellW));
                    } else if (d > daysInMonth) {
                        output.append(" ".repeat(cellW));
                    } else {
                        String lunar = lunarInfo.getOrDefault(d, "");
                        // 农历最多显示4列宽（2个汉字）
                        lunar = AnsiUtils.truncateToWidth(lunar, 4);
                        int lPad = Math.max(0, cellW - AnsiUtils.displayWidth(lunar));
                        String lunarColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);
                        output.append(lunarColor).append(lunar).append(AnsiEscapes.RESET).append(" ".repeat(lPad));
                        d++;
                    }
                    if (j < 6) output.append(" ".repeat(gap));
                }
                output.append(" ".repeat(rightPad));
                output.append(borderColor).append(borderChars.vertical()).append(AnsiEscapes.RESET).append("\n");
            }
        }
        output.append(borderColor).append(borderChars.bottomLeft()).append(borderChars.hLine(innerW)).append(borderChars.bottomRight()).append(AnsiEscapes.RESET);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (selectedDay > 1) {
                    selectedDay--;
                } else {
                    // 回到上月最后一天
                    java.time.YearMonth prevYm = java.time.YearMonth.of(year, month).minusMonths(1);
                    year = prevYm.getYear();
                    month = prevYm.getMonthValue();
                    selectedDay = prevYm.lengthOfMonth();
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                java.time.YearMonth ym = java.time.YearMonth.of(year, month);
                if (selectedDay < ym.lengthOfMonth()) {
                    selectedDay++;
                } else {
                    // 进入下月第一天
                    java.time.YearMonth nextYm = ym.plusMonths(1);
                    year = nextYm.getYear();
                    month = nextYm.getMonthValue();
                    selectedDay = 1;
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_UP, 'k' -> {
                if (selectedDay > 7) {
                    selectedDay -= 7;
                } else {
                    // 上月同位置
                    java.time.YearMonth prevYm = java.time.YearMonth.of(year, month).minusMonths(1);
                    year = prevYm.getYear();
                    month = prevYm.getMonthValue();
                    int target = selectedDay - 7 + prevYm.lengthOfMonth();
                    selectedDay = Math.min(target, prevYm.lengthOfMonth());
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_DOWN, 'j' -> {
                java.time.YearMonth ym2 = java.time.YearMonth.of(year, month);
                if (selectedDay + 7 <= ym2.lengthOfMonth()) {
                    selectedDay += 7;
                } else {
                    // 下月同位置
                    java.time.YearMonth nextYm = ym2.plusMonths(1);
                    year = nextYm.getYear();
                    month = nextYm.getMonthValue();
                    int overflow = selectedDay + 7 - ym2.lengthOfMonth();
                    selectedDay = Math.min(overflow, nextYm.lengthOfMonth());
                }
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_UP -> {
                // 上一年
                year--;
                java.time.YearMonth ym3 = java.time.YearMonth.of(year, month);
                if (selectedDay > ym3.lengthOfMonth()) selectedDay = ym3.lengthOfMonth();
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_PAGE_DOWN -> {
                // 下一年
                year++;
                java.time.YearMonth ym4 = java.time.YearMonth.of(year, month);
                if (selectedDay > ym4.lengthOfMonth()) selectedDay = ym4.lengthOfMonth();
                yield true;
            }
            default -> false;
        };
    }
}
