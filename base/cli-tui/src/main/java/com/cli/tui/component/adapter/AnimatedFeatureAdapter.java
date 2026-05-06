package com.cli.tui.component.adapter;

import com.cli.tui.theme.ThemeColors;

/**
 * 带动画支持的 Feature 适配器
 */
public abstract class AnimatedFeatureAdapter extends FeatureAdapter {

    protected boolean running = true;

    public AnimatedFeatureAdapter(String name, String description) {
        super(name, description);
    }

    /**
     * 动画更新 - 每帧调用
     */
    public void tick() {
        if (running) {
            animate();
        }
    }

    /**
     * 暂停动画
     */
    public void pause() {
        this.running = false;
    }

    /**
     * 继续动画
     */
    public void resume() {
        this.running = true;
    }

    /**
     * 是否运行中
     */
    public boolean isRunning() {
        return running;
    }

    /**
     * 执行动画逻辑 - 子类实现
     */
    protected abstract void animate();
}
