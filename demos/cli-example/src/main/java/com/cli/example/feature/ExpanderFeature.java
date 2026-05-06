package com.cli.example.feature;

import com.cli.tui.component.Expander;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 可展开面板功能 - Expander 组件演示
 */
public class ExpanderFeature extends FeatureAdapter {

    private final List<Expander> expanders = new ArrayList<>();
    private int selectedIndex = 0;

    public ExpanderFeature() {
        super("Expander", "可展开面板 - 独立折叠内容区");

        expanders.add(new Expander(50).title("Getting Started").content(
            "欢迎使用本应用！\n\n快速上手：\n• 创建账户\n• 配置个人资料\n• 探索各项功能"
        ).expanded(true));

        expanders.add(new Expander(50).title("System Requirements").content(
            "最低配置：\n• Java 17+\n• 2GB 内存\n• 100MB 磁盘空间\n\n推荐配置：\n• Java 21\n• 4GB 内存\n• SSD 存储"
        ));

        expanders.add(new Expander(50).title("Advanced Settings").content(
            "高级选项：\n• 日志级别: DEBUG\n• 缓存大小: 256MB\n• 并发线程: 8\n• 超时设置: 30s"
        ));

        expanders.add(new Expander(50).title("Troubleshooting").content(
            "常见问题：\n问：启动失败？\n答：检查端口占用。\n\n问：性能缓慢？\n答：增加内存分配。"
        ));
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        int ew = Math.min(50, Math.max(30, width - 4));
        for (Expander e : expanders) {
            e.theme(colors);
            e.resize(ew, e.getHeight());
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Expander 可展开面板演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("Space/Enter: 展开/折叠  ↑↓: 切换面板", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        for (int i = 0; i < expanders.size(); i++) {
            if (i == selectedIndex) {
                sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
            }
            sb.append(expanders.get(i).render());
            sb.append(com.cli.tui.core.AnsiEscapes.RESET);
            sb.append("\n\n");
        }

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedIndex = Math.min(expanders.size() - 1, selectedIndex + 1);
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedIndex = Math.max(0, selectedIndex - 1);
        } else if (key == ' ' || key == '\n' || key == '\r') {
            expanders.get(selectedIndex).handleKey(key);
        }
    }

    @Override
    public void reset() {
        selectedIndex = 0;
        for (Expander e : expanders) {
            e.expanded(false);
        }
        expanders.get(0).expanded(true);
    }
}
