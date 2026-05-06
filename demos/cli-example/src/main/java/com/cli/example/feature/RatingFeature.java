package com.cli.example.feature;

import com.cli.tui.component.RatingComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 评级功能 - 组合 RatingComponent 组件
 */
public class RatingFeature extends FeatureAdapter {

    private final RatingComponent rating;

    public RatingFeature() {
        super("Rating", "评级 - 五星评分");
        this.rating = new RatingComponent();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        rating.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("RatingComponent 评级组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 评级
        sb.append("  Rating: ").append(rating.render()).append("\n\n");

        // 当前评分
        sb.append(colors.accentFgAnsi()).append(">> ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("Current Rating: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.goodFgAnsi()).append(rating.getRating()).append("/5").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        rating.handleKey(key);
    }

    @Override
    public void reset() {
        rating.setRating(0);
    }
}