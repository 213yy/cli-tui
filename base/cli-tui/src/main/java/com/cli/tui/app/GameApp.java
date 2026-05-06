package com.cli.tui.app;

import com.cli.tui.TuiApp;

/**
 * 游戏应用基类 — 提供通用游戏状态管理
 * 子类只需实现游戏逻辑（tick/update/render）
 *
 * 游戏状态：PLAYING / PAUSED / GAME_OVER / MENU
 */
public abstract class GameApp extends TuiApp {

    // 游戏状态常量
    protected static final int STATE_MENU = 0;
    protected static final int STATE_PLAYING = 1;
    protected static final int STATE_PAUSED = 2;
    protected static final int STATE_GAME_OVER = 3;

    protected int gameState = STATE_MENU;
    protected int score = 0;
    protected int level = 1;
    protected int highScore = 0;
    protected String playerName = "Player";

    // tick 计数器（子类可用于控制游戏速度）
    protected int tickCount = 0;

    protected GameApp() {
        super();
    }

    /** 游戏主循环 tick（每帧调用） */
    protected void onTick() {
        if (gameState == STATE_PLAYING) {
            tickCount++;
            update();
        }
    }

    /** 游戏逻辑更新（子类实现） */
    protected abstract void update();

    /** 重置游戏状态 */
    protected void resetGame() {
        score = 0;
        level = 1;
        tickCount = 0;
        gameState = STATE_PLAYING;
    }

    /** 暂停/恢复 */
    protected void togglePause() {
        if (gameState == STATE_PLAYING) {
            gameState = STATE_PAUSED;
        } else if (gameState == STATE_PAUSED) {
            gameState = STATE_PLAYING;
        }
    }

    /** 加分 */
    protected void addScore(int points) {
        score += points;
        if (score > highScore) {
            highScore = score;
        }
    }

    /** 升级 */
    protected void nextLevel() {
        level++;
    }

    /** 游戏结束 */
    protected void gameOver() {
        gameState = STATE_GAME_OVER;
        if (score > highScore) {
            highScore = score;
        }
    }

    /** 开始游戏 */
    protected void startGame() {
        resetGame();
        gameState = STATE_PLAYING;
    }

    /** 是否在游戏中 */
    protected boolean isPlaying() {
        return gameState == STATE_PLAYING;
    }

    /** 是否暂停 */
    protected boolean isPaused() {
        return gameState == STATE_PAUSED;
    }

    /** 是否游戏结束 */
    protected boolean isGameOver() {
        return gameState == STATE_GAME_OVER;
    }

    /** 格式化分数显示 */
    protected String formatScore() {
        return String.format("Score: %d | Level: %d | High: %d", score, level, highScore);
    }
}
