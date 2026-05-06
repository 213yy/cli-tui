package com.cli.example.feature;

import com.cli.tui.component.CardComponent;
import com.cli.tui.component.TextComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

import java.util.ArrayList;
import java.util.List;

/**
 * 卡片功能 - 组合 CardComponent 组件
 */
public class CardFeature extends FeatureAdapter {

    private int selectedCard = 0;
    private final List<CardComponent> cards = new ArrayList<>();

    public CardFeature() {
        super("Card", "卡片 - 信息聚合展示");

        // 创建卡片组件
        cards.add(createCard("User Profile", "用户信息", "Name: John Doe\nEmail: john@example.com\nRole: Administrator"));
        cards.add(createCard("System Status", "系统状态", "CPU: 45%\nMemory: 67%\nDisk: 234GB free"));
        cards.add(createCard("Quick Actions", "快捷操作", "[S] Settings\n[D] Dashboard\n[R] Reports\n[U] Users"));
        cards.add(createCard("Recent Activity", "最近活动", "12:30 - File uploaded\n12:25 - User login\n12:20 - Backup completed"));
        cards.add(createCard("Statistics", "数据统计", "Total Users: 1,234\nActive Today: 89\nNew This Week: 23"));
    }

    private CardComponent createCard(String title, String footer, String content) {
        CardComponent card = new CardComponent(25, 8);
        card.setTitle(title);
        card.setFooter(footer);
        card.setContent(new TextComponent(content));
        return card;
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        // 设置主题并自适应宽度
        int cardW = Math.max(20, (width - 8) / 2);
        for (CardComponent card : cards) {
            card.theme(colors);
            card.resize(cardW, card.getHeight());
        }

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("CardComponent 卡片组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 卡片网格（两张卡片逐行并排显示）
        int rows = (cards.size() + 1) / 2;
        for (int r = 0; r < rows; r++) {
            int leftIdx = r * 2;
            int rightIdx = leftIdx + 1;

            String[] leftLines = cards.get(leftIdx).render().split("\n", -1);
            String[] rightLines = rightIdx < cards.size()
                    ? cards.get(rightIdx).render().split("\n", -1)
                    : new String[0];

            int maxLines = Math.max(leftLines.length, rightLines.length);
            for (int i = 0; i < maxLines; i++) {
                String leftLine = i < leftLines.length ? leftLines[i] : "";
                String rightLine = i < rightLines.length ? rightLines[i] : "";

                if (leftIdx == selectedCard) {
                    sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
                }
                sb.append(leftLine);
                if (leftIdx == selectedCard) {
                    sb.append(com.cli.tui.core.AnsiEscapes.RESET);
                }

                if (rightIdx < cards.size()) {
                    sb.append("  ");
                    if (rightIdx == selectedCard) {
                        sb.append(com.cli.tui.core.AnsiEscapes.REVERSE);
                    }
                    sb.append(rightLine);
                    if (rightIdx == selectedCard) {
                        sb.append(com.cli.tui.core.AnsiEscapes.RESET);
                    }
                }
                sb.append("\n");
            }
            sb.append("\n");
        }

        // 选中卡片详情
        sb.append(colors.mutedFgAnsi()).append("-".repeat(Math.max(0, innerW - 2))).append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("选中卡片: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(cards.get(selectedCard).getTitle()).append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append("\n\n");

        // 提示
        sb.append(colors.mutedFgAnsi());
        sb.append(com.cli.tui.core.AnsiUtils.centerText("[j/k] 移动卡片  [Space] 查看详情  [R] 重置", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        if (key == 'r' || key == 'R') {
            selectedCard = 0;
            return;
        }

        if (key == 'j' || key == com.cli.tui.input.KeyResolver.KEY_DOWN) {
            selectedCard = (selectedCard + 2) % cards.size();
        } else if (key == 'k' || key == com.cli.tui.input.KeyResolver.KEY_UP) {
            selectedCard = (selectedCard - 2 + cards.size()) % cards.size();
        } else if (key == 'l' || key == com.cli.tui.input.KeyResolver.KEY_RIGHT) {
            if (selectedCard % 2 == 0) selectedCard++;
        } else if (key == 'h' || key == com.cli.tui.input.KeyResolver.KEY_LEFT) {
            if (selectedCard % 2 == 1) selectedCard--;
        }
    }

    @Override
    public void reset() {
        selectedCard = 0;
    }
}