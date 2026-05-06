package com.cli.example.feature;

import com.cli.core.plugin.Plugin;
import com.cli.core.plugin.PluginManager;
import com.cli.core.plugin.StatusContributor;
import com.cli.example.plugin.TimePlugin;
import com.cli.tui.component.adapter.FeatureAdapter;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.theme.ThemeColors;

import java.util.List;

/**
 * 插件系统功能示例
 * 演示 PluginManager 的加载、扩展点查询和插件生命周期
 */
public class PluginFeature extends FeatureAdapter {

    private final PluginManager pluginManager;
    private String feedback = "";

    public PluginFeature() {
        super("Plugin", "插件系统 - PluginManager/扩展点/生命周期");

        // 手动创建并注册插件（实际应用中通过 ServiceLoader 自动发现）
        this.pluginManager = new PluginManager();
        pluginManager.registerPlugin(new TimePlugin());
        pluginManager.loadPlugins();
    }

    @Override
    protected String doRender(int width, int height, ThemeColors colors) {
        StringBuilder sb = new StringBuilder();
        String fg = colors.fgAnsi();
        String muted = colors.mutedFgAnsi();
        String accent = colors.accentFgAnsi();
        String good = colors.goodFgAnsi();
        String reset = AnsiEscapes.RESET;

        // 标题
        sb.append(colors.titleFgAnsi()).append(AnsiEscapes.BOLD);
        sb.append(AnsiUtils.centerText("Plugin 插件系统演示", width));
        sb.append(reset).append("\n\n");

        List<Plugin> plugins = pluginManager.getPlugins();

        // 插件列表
        sb.append(accent).append("已加载插件 (").append(plugins.size()).append(")").append(reset).append("\n");
        for (Plugin p : plugins) {
            sb.append("  ").append(good).append("●").append(reset);
            sb.append(" ").append(fg).append(p.name()).append(reset);
            sb.append(muted).append(" v").append(p.version()).append(reset);
            sb.append(" [").append(p.id()).append("]");
            if (!p.description().isEmpty()) {
                sb.append(" - ").append(muted).append(p.description()).append(reset);
            }
            sb.append("\n");
        }

        // 扩展点展示
        List<StatusContributor> contributors = pluginManager.getExtensions(StatusContributor.class);
        sb.append("\n").append(accent).append("StatusContributor 扩展点 (").append(contributors.size()).append(")").append(reset).append("\n");
        for (StatusContributor c : contributors) {
            sb.append("  ").append(fg).append(c.statusText()).append(reset).append("\n");
        }

        // 操作反馈
        if (!feedback.isEmpty()) {
            sb.append("\n").append(good).append("[操作] ").append(reset).append(fg).append(feedback).append(reset).append("\n");
        }

        // 键盘提示
        sb.append("\n").append(muted);
        sb.append(AnsiUtils.centerText("R:Reload  S:Shutdown  Enter:Status", width));
        sb.append(reset);

        return sb.toString();
    }

    @Override
    public void handleKey(int key) {
        switch (key) {
            case 'r', 'R' -> {
                pluginManager.shutdownPlugins();
                pluginManager.registerPlugin(new TimePlugin());
                pluginManager.loadPlugins();
                feedback = "插件已重新加载";
            }
            case 's', 'S' -> {
                pluginManager.shutdownPlugins();
                feedback = "所有插件已关闭";
            }
            case '\n', '\r' -> {
                List<StatusContributor> contributors = pluginManager.getExtensions(StatusContributor.class);
                feedback = contributors.isEmpty() ? "无扩展点" : contributors.get(0).statusText().trim();
            }
        }
    }

    @Override
    public void reset() {
        feedback = "";
    }

    @Override
    public String getKeyHint() {
        return "R:Reload  S:Shutdown  Enter:Status";
    }
}
