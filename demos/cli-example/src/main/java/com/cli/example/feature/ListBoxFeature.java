package com.cli.example.feature;

import com.cli.tui.component.ListBox;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;

import java.util.Arrays;

/**
 * 列表框功能 - 继承 FeatureAdapter，组合 cli-tui ListBox 组件
 */
public class ListBoxFeature extends FeatureAdapter {

    // 数据项
    private static final String[] ITEMS = {
        "Option 1 - 系统设置",
        "Option 2 - 网络配置",
        "Option 3 - 用户管理",
        "Option 4 - 安全策略",
        "Option 5 - 备份恢复",
        "Option 6 - 性能监控",
        "Option 7 - 日志分析",
        "Option 8 - 告警配置",
        "Option 9 - 自动化任务",
        "Option 10 - 报表导出",
        "Option 11 - API管理",
        "Option 12 - 集成配置",
        "Option 13 - 数据库管理",
        "Option 14 - 缓存配置",
        "Option 15 - 消息队列",
        "Option 16 - 容器编排",
        "Option 17 - 服务网格",
        "Option 18 - 负载均衡",
        "Option 19 - 证书管理",
        "Option 20 - 审计日志"
    };

    public ListBoxFeature() {
        super("ListBox", "列表框 - 选择与过滤");
        // 组合 cli-tui ListBox 组件
        ListBox listBox = new ListBox(10);
        listBox.setItems(Arrays.asList(ITEMS));
        this.component = listBox;
    }

    @Override
    protected String doRender(int width, int height, com.cli.tui.theme.ThemeColors colors) {
        ListBox listBox = (ListBox) component;
        listBox.setTheme(colors);
        listBox.resize(Math.min(50, width), height);

        StringBuilder sb = new StringBuilder();
        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("ListBox 列表框组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n");

        // 列表框
        sb.append(listBox.render());

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            ((ListBox) component).setSelectedIndex(0);
            return;
        }
        if (key >= '1' && key <= '9') {
            int idx = (key - '1') * (ITEMS.length / 9);
            if (idx < ITEMS.length) {
                ((ListBox) component).setSelectedIndex(idx);
            }
            return;
        }
        if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            int current = ((ListBox) component).getSelectedIndex();
            if (current > 0) {
                ((ListBox) component).setSelectedIndex(current - 1);
            }
            return;
        }
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            int current = ((ListBox) component).getSelectedIndex();
            if (current < ITEMS.length - 1) {
                ((ListBox) component).setSelectedIndex(current + 1);
            }
            return;
        }
    }

    @Override
    public void reset() {
        ((ListBox) component).setSelectedIndex(0);
    }
}
