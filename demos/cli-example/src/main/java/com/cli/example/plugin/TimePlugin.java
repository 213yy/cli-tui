package com.cli.example.plugin;

import com.cli.core.plugin.Plugin;
import com.cli.core.plugin.PluginContext;
import com.cli.core.plugin.StatusContributor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间显示插件示例
 * 演示插件生命周期和扩展点注册
 */
public class TimePlugin implements Plugin, StatusContributor {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private boolean active = false;

    @Override
    public String id() {
        return "time-plugin";
    }

    @Override
    public String name() {
        return "Time Display";
    }

    @Override
    public String version() {
        return "1.0.0";
    }

    @Override
    public String description() {
        return "在状态栏显示当前时间";
    }

    @Override
    public int priority() {
        return 10; // 高优先级，先加载
    }

    @Override
    public void onInit(PluginContext context) {
        active = true;
        System.out.println("[" + id() + "] 插件已初始化");
    }

    @Override
    public void onDestroy() {
        active = false;
        System.out.println("[" + id() + "] 插件已关闭");
    }

    @Override
    public String statusText() {
        if (!active) return "";
        return " " + LocalTime.now().format(TIME_FMT) + " ";
    }
}
