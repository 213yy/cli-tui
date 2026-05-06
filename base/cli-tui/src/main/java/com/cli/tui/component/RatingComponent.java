package com.cli.tui.component;

import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.theme.ThemeColors;

/**
 * 评级组件 - 星級评分
 */
public class RatingComponent extends BaseComponent {

    private int maxStars = 5;
    private int currentRating = 0;
    private int selectedStar = 0;
    private ThemeColors themeColors;

    public RatingComponent() {
        super("Rating", 20, 1);
    }

    public RatingComponent setMaxStars(int max) {
        this.maxStars = max;
        return this;
    }

    public RatingComponent setRating(int rating) {
        this.currentRating = Math.max(0, Math.min(maxStars, rating));
        return this;
    }

    public int getRating() {
        return currentRating;
    }

    public RatingComponent theme(ThemeColors colors) {
        this.themeColors = colors;
                markDirty();
        return this;
    }

    @Override
    protected String doRender() {
        output.setLength(0);
        String activeColor = themeColors != null ? themeColors.goodFgAnsi() : AnsiEscapes.fg256(255, 184, 77);
        String inactiveColor = themeColors != null ? themeColors.mutedFgAnsi() : AnsiEscapes.fg256(128, 128, 128);

        for (int i = 0; i < maxStars; i++) {
            if (i < currentRating) {
                output.append(activeColor).append("★").append(AnsiEscapes.RESET);
            } else {
                output.append(inactiveColor).append("☆").append(AnsiEscapes.RESET);
            }
        }
        output.append(" ").append(currentRating).append("/").append(maxStars);
        return output.toString();
    }

    @Override
    public boolean handleKey(int key) {
        return switch (key) {
            case com.cli.tui.input.KeyResolver.KEY_LEFT, 'h' -> {
                if (currentRating > 0) currentRating--;
                yield true;
            }
            case com.cli.tui.input.KeyResolver.KEY_RIGHT, 'l' -> {
                if (currentRating < maxStars) currentRating++;
                yield true;
            }
            default -> false;
        };
    }
}
