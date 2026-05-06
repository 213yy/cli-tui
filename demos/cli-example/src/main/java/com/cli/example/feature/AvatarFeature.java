package com.cli.example.feature;

import com.cli.tui.component.AvatarComponent;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.theme.ThemeColors;

/**
 * 头像功能 - 用户头像展示
 */
public class AvatarFeature extends FeatureAdapter {

    private final AvatarComponent avatar;

    public AvatarFeature() {
        super("Avatar", "头像 - 用户标识展示");
        this.avatar = new AvatarComponent("JD");
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        avatar.theme(colors);

        StringBuilder sb = new StringBuilder();
        int innerW = width;

        // 标题
        sb.append(colors.titleFgAnsi()).append(com.cli.tui.core.AnsiEscapes.BOLD);
        sb.append(com.cli.tui.core.AnsiUtils.centerText("AvatarComponent 头像组件演示", innerW));
        sb.append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        // 头像展示（保持小尺寸，取消缩进）
        avatar.resize(Math.max(6, width / 6), avatar.getHeight());
        sb.append(avatar.render()).append("\n\n");

        // 用户信息
        sb.append(colors.accentFgAnsi()).append("  Name: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("John Doe").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(colors.accentFgAnsi()).append("  Role: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.infoFgAnsi()).append("Administrator").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n");

        sb.append(colors.accentFgAnsi()).append("  Email: ").append(com.cli.tui.core.AnsiEscapes.RESET);
        sb.append(colors.fgAnsi()).append("admin@example.com").append(com.cli.tui.core.AnsiEscapes.RESET).append("\n\n");

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        avatar.handleKey(key);
    }

    @Override
    public void reset() {
        avatar.setInitials("JD");
    }
}
