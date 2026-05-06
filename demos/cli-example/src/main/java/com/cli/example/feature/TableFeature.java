package com.cli.example.feature;

import com.cli.tui.component.TableComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

/**
 * 表格功能 - 组合 TableComponent 组件
 */
public class TableFeature extends FeatureAdapter {

    private static final int VISIBLE_ROWS = 15;

    // 表格数据
    private static final String[][] DATA = {
        {"1", "CPU", "Intel i7-12700K", "12 Cores", "95", "Active", "$450", "USA", "New York"},
        {"2", "Memory", "64 GB DDR5", "4800 MHz", "90", "Active", "$280", "China", "Shenzhen"},
        {"3", "GPU", "NVIDIA RTX 4090", "24 GB", "98", "Active", "$1599", "Japan", "Tokyo"},
        {"4", "Disk", "Samsung 990 Pro", "2 TB NVMe", "85", "Idle", "$180", "Germany", "Berlin"},
        {"5", "Network", "10 Gbps Ethernet", "Full Duplex", "92", "Active", "$89", "UK", "London"},
        {"6", "Display", "LG UltraGear", "4K 144Hz", "88", "Active", "$599", "Korea", "Seoul"},
        {"7", "Audio", "Realtek ALC4080", "7.1 Channel", "80", "Idle", "$150", "USA", "LA"},
        {"8", "USB", "USB 3.2 Gen2x2", "20 Gbps", "87", "Active", "$45", "China", "Beijing"},
        {"9", "散热", "NZXT Kraken X73", "360mm AIO", "93", "Active", "$320", "Taiwan", "Taipei"},
        {"10", "电源", "Corsair RM1000x", "1000W Gold", "95", "Active", "$180", "USA", "Chicago"},
        {"11", "主板", "ASUS ROG Maximus", "Z790 Hero", "91", "Active", "$629", "Japan", "Osaka"},
        {"12", "机箱", "NZXT H7 Flow", "ATX Mid-Tower", "88", "Active", "$139", "UK", "Manchester"}
    };

    private final TableComponent table;

    public TableFeature() {
        super("Table", "表格组件 - 数据展示与导航");

        // 创建表格组件 - 列宽已调整为能完整显示数据内容
        // 数据分析：ID(2), Name(7), Model(15), Spec(10), Score(4), Status(6), Price(6), Origin(8), City(13)
        this.table = new TableComponent(VISIBLE_ROWS, 2, 7, 15, 10, 4, 6, 6, 8, 13);
        this.table.title("TableComponent 表格组件演示");
        this.table.headers("ID", "Name", "Model", "Spec", "Score", "Sta", "Price", "Origin", "City");
        // 使用默认 ASCII 边框，避免 Unicode 显示问题

        // 添加数据行
        for (String[] row : DATA) {
            table.addRow(row);
        }
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 不设置 panelWidth，让表格使用原始列宽显示完整数据
        // 如果窗口太窄，表格会超出，由父容器裁剪
        table.theme(colors);

        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("TableComponent 表格组件演示", width - 4));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 表格内容
        sb.append(table.render());

        // 选中数据提示
        String[] selectedRow = DATA[table.getCursor()];
        sb.append("\n");
        sb.append(colors.infoFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("选中: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.accentFgAnsi()).append(selectedRow[1]).append(" - ").append(selectedRow[2]).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(" | Score: ").append(colors.goodFgAnsi()).append(selectedRow[4]).append("%").append(com.cli.tui.core.AnsiEscapes.RESET);

        // 提示
        sb.append("\n");
        sb.append(colors.mutedFgAnsi());
        sb.append("[j/k] 上下 | [PgUp/PgDn] 翻页 | [Enter] 详情 | [Home/End] 首/末").append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        // 先尝试让表格组件处理基础按键（上下移动）
        if (key == KeyResolver.KEY_UP || key == 'k') {
            table.moveUp();
            return;
        } else if (key == KeyResolver.KEY_DOWN || key == 'j') {
            table.moveDown();
            return;
        } else if (key == KeyResolver.KEY_PAGE_UP) {
            table.movePageUp();
            return;
        } else if (key == KeyResolver.KEY_PAGE_DOWN) {
            table.movePageDown();
            return;
        } else if (key == KeyResolver.KEY_HOME) {
            table.moveToTop();
            return;
        } else if (key == KeyResolver.KEY_END) {
            table.moveToBottom();
            return;
        } else if (key >= '1' && key <= '9') {
            int idx = key - '1';
            if (idx < DATA.length) {
                table.setCursor(idx);
            }
            return;
        }

        // 回车显示详情
        if (key == '\n' || key == '\r') {
            table.executeEnter();
        }
    }

    @Override
    public void reset() {
        table.setCursor(0);
    }
}
