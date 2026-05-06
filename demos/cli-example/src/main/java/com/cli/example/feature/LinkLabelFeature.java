package com.cli.example.feature;

import com.cli.tui.component.LinkLabel;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * LinkLabel 功能示例 - 链接标签演示
 * 模拟帮助页面，展示带下划线的可点击文本
 */
public class LinkLabelFeature extends FeatureAdapter {

    private int focusIdx = 0;
    private String clickedLabel = null;
    private final List<LinkLabel> links = new ArrayList<>();

    public LinkLabelFeature() {
        super("LinkLabel", "链接标签 - 带下划线的可点击文本");

        links.add(createLink("了解更多", "about"));
        links.add(createLink("查看文档", "docs"));
        links.add(createLink("提交反馈", "feedback"));
        links.add(createLink("访问官网", "official"));
    }

    private LinkLabel createLink(String text, String url) {
        LinkLabel link = new LinkLabel(text);
        link.setUrl(url);
        link.setAction(() -> clickedLabel = text);
        return link;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();

        // 更新各链接的主题与焦点状态
        for (int i = 0; i < links.size(); i++) {
            LinkLabel link = links.get(i);
            link.setTheme(colors);
            link.setFocused(i == focusIdx);
            link.setHovered(false);
        }

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("LinkLabel 链接标签组件演示", width));
        sb.append(AnsiEscapes.RESET).append("\n\n");

        // 说明文本
        sb.append(colors.fgAnsi()).append("欢迎使用本系统，您可以通过以下链接获取更多信息：").append(AnsiEscapes.RESET).append("\n\n");

        // 渲染链接列表
        for (LinkLabel link : links) {
            sb.append("  ");
            sb.append(link.render());
            sb.append("\n\n");
        }

        // 分隔线
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, width - 2))).append(AnsiEscapes.RESET).append("\n\n");

        // 点击反馈
        if (clickedLabel != null) {
            sb.append(colors.goodFgAnsi()).append("[OK] ").append(AnsiEscapes.RESET);
            sb.append(colors.fgAnsi()).append("已点击: ").append(AnsiEscapes.RESET);
            sb.append(colors.accentFgAnsi()).append(clickedLabel).append(AnsiEscapes.RESET);
            sb.append("\n\n");
        }

        // 操作提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[↑/↓] 切换焦点  [Enter/Space] 触发  [R] 重置", width));
        sb.append(AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            reset();
            return;
        }

        switch (key) {
            case KeyResolver.KEY_UP -> focusIdx = Math.max(0, focusIdx - 1);
            case KeyResolver.KEY_DOWN -> focusIdx = Math.min(links.size() - 1, focusIdx + 1);
            case '\n', '\r', ' ' -> {
                if (!links.isEmpty()) {
                    links.get(focusIdx).handleKey(key);
                }
            }
        }
    }

    @Override
    public void reset() {
        focusIdx = 0;
        clickedLabel = null;
    }
}
