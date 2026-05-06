package com.cli.snake;

import com.cli.tui.TuiApp;
import com.cli.tui.app.CliApplication;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.ThemeColors;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 贪吃蛇游戏 - 真实完整实现
 * 特性：方向蛇头、特殊食物、精美画面、撞墙模式切换、高分榜
 */
public class SnakeApp extends TuiApp {

    private static final int STATE_IDLE = 0;
    private static final int STATE_PLAYING = 1;
    private static final int STATE_PAUSED = 2;
    private static final int STATE_GAMEOVER = 3;

    private int gameState = STATE_IDLE;
    private int score = 0;
    private int level = 1;
    private int snakeLength = 4;
    private int foodsEaten = 0;
    private boolean wallMode = false; // false=穿墙, true=撞墙死

    // 最高分
    private List<ScoreEntry> scores = new ArrayList<>();

    // 蛇状态
    private List<int[]> snake = new ArrayList<>();
    private List<Food> foods = new ArrayList<>();
    private int dirX = 1, dirY = 0;
    private int nextDirX = 1, nextDirY = 0;
    private int tickCount = 0;
    private int ticksPerMove = 6;
    private int gameInnerW, gameInnerH;

    // 特殊效果
    private int gameOverTick = 0;
    private int sparkleTick = 0;
    private boolean newHighScore = false;

    // 装饰
    private List<int[]> decorations = new ArrayList<>();

    // 随机
    private Random rand = new Random();

    public SnakeApp() {
        super();
        colors = ThemeColors.defaultColors();
        initScores();
    }

    private void initScores() {
        scores.add(new ScoreEntry("Alice", 980, "2026-04-20", 9));
        scores.add(new ScoreEntry("Bob", 756, "2026-04-18", 8));
        scores.add(new ScoreEntry("Charlie", 540, "2026-04-15", 7));
        scores.add(new ScoreEntry("Diana", 320, "2026-04-10", 6));
    }

    private int getBestScore() {
        return scores.isEmpty() ? 0 : scores.stream().mapToInt(s -> s.score).max().orElse(0);
    }

    private void checkHighScore() {
        newHighScore = score > getBestScore();
        if (newHighScore) {
            scores.add(0, new ScoreEntry("You", score, "Now", level));
            if (scores.size() > 5) scores.remove(scores.size() - 1);
        }
    }

    @Override
    protected void initLayout(int w, int h) {
        // 动态布局
    }

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        // TitleBar
        String status = switch (gameState) {
            case STATE_IDLE -> "* IDLE";
            case STATE_PLAYING -> "o RUNNING";
            case STATE_PAUSED -> "* PAUSED";
            case STATE_GAMEOVER -> "x GAMEOVER";
            default -> "";
        };
        String titleContent = new TitleBar("Snake Game", w - 2)
            .setLeftInfo(status)
            .setRightInfo("+/-:Speed W:Wall T=Theme Q=Quit | B=Border")
            .render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset).append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        int contentH = Math.max(3, h - 4);
        int infoW = Math.min(22, w / 5);
        int gameW = w - infoW - 3;
        int gameInnerW = Math.max(3, gameW - 2);
        int gameInnerH = Math.max(3, contentH - 2);

        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(infoW - 2)).append(borderChars.topRight()).append(" ")
          .append(borderChars.topLeft()).append(borderChars.hLine(gameW - 2)).append(borderChars.topRight()).append(reset).append("\n");

        String[] gameLines = renderGameArea(gameInnerW, gameInnerH);

        for (int i = 0; i < contentH - 2; i++) {
            sb.append(border).append(borderChars.vertical()).append(reset).append("  ");
            String infoLine = getInfoLine(i, infoW - 6);
            int infoDw = AnsiUtils.displayWidth(infoLine);
            sb.append(infoLine);
            if (infoDw < infoW - 6) sb.append(" ".repeat(infoW - 6 - infoDw));
            sb.append("  ").append(border).append(borderChars.vertical()).append(reset);
            sb.append(" ");

            if (i < gameLines.length) {
                String line = gameLines[i];
                int lineW = AnsiUtils.displayWidth(line);
                if (lineW > gameW - 2) {
                    sb.append(AnsiUtils.truncateToWidth(line, gameW - 2));
                } else {
                    sb.append(line);
                    sb.append(" ".repeat(Math.max(0, gameW - 2 - lineW)));
                }
            } else {
                sb.append(" ".repeat(gameW - 2));
            }
            sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        }

        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(infoW - 2)).append(borderChars.bottomRight()).append(" ")
          .append(borderChars.bottomLeft()).append(borderChars.hLine(gameW - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // StatusBar
        String rightText = switch (gameState) {
            case STATE_IDLE -> "^v<>:Aim | P:Start | +/-:Speed | W:Wall | T:Theme | q:Quit";
            case STATE_PLAYING -> "^v<>:Move | P:Pause | +/-:Speed | W:Wall | T:Theme | q:Quit";
            case STATE_PAUSED -> "^v<>:Aim | P:Resume | R:Restart | +/-:Speed | W:Wall | T:Theme | q:Quit";
            case STATE_GAMEOVER -> "R:Restart | +/-:Speed | W:Wall | T:Theme | q:Quit";
            default -> "T:Theme | q:Quit";
        };
        String wallLabel = wallMode ? "DEATH" : "WRAP";
        StatusBar statusBar = new StatusBar(w)
            .setLeftText("[Lv " + level + "]")
            .setCenterText("Score: " + score + " | Best: " + getBestScore()
                + " | Spd: " + getSpeedLabel() + " | Wall: " + wallLabel + " | Len: " + snakeLength + " | Bdr: " + currentBorderStyle.abbreviation())
            .setRightText(rightText);
        sb.append(statusBar.render());

        return sb.toString();
    }

    private String getSpeedLabel() {
        if (ticksPerMove <= 2) return "MAX";
        if (ticksPerMove <= 4) return "Fast";
        if (ticksPerMove <= 6) return "Norm";
        if (ticksPerMove <= 10) return "Slow";
        return "Slowest";
    }

    private String[] renderGameArea(int innerW, int innerH) {
        this.gameInnerW = innerW;
        this.gameInnerH = innerH;
        sparkleTick++;

        String[] lines = new String[innerH];
        for (int y = 0; y < innerH; y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < innerW; x++) {
                if (y == 0 || y == innerH - 1) {
                    line.append(AnsiEscapes.fg256(80, 80, 80)).append("#").append(AnsiEscapes.RESET);
                } else if (x == 0 || x == innerW - 1) {
                    line.append(AnsiEscapes.fg256(80, 80, 80)).append("#").append(AnsiEscapes.RESET);
                } else {
                    if (gameState == STATE_IDLE) {
                        renderIdleScreen(line, x, y, innerW, innerH);
                    } else if (gameState == STATE_PAUSED) {
                        renderPausedScreen(line, x, y, innerW, innerH);
                    } else if (gameState == STATE_GAMEOVER) {
                        renderGameOverScreen(line, x, y, innerW, innerH);
                    } else {
                        renderPlaying(line, x, y);
                    }
                }
            }
            lines[y] = line.toString();
        }
        return lines;
    }

    private void renderIdleScreen(StringBuilder line, int x, int y, int w, int h) {
        String title = "SNAKE";
        String subtitle = "PRESS P TO START";
        String hint = "Arrow keys to aim";
        int cx = w / 2;
        int cy = h / 2;
        int tx = cx - title.length() / 2;
        int sx = cx - subtitle.length() / 2;
        int hx = cx - hint.length() / 2;

        if (y == cy - 2 && x >= tx && x < tx + title.length()) {
            boolean bright = (sparkleTick % 6) < 3;
            String color = bright ? AnsiEscapes.fg256(0, 255, 100) : AnsiEscapes.fg256(0, 180, 60);
            line.append(AnsiEscapes.BOLD).append(color).append(title.charAt(x - tx)).append(AnsiEscapes.RESET);
        } else if (y == cy && x >= sx && x < sx + subtitle.length()) {
            line.append(AnsiEscapes.fg256(200, 200, 0)).append(subtitle.charAt(x - sx)).append(AnsiEscapes.RESET);
        } else if (y == cy + 2 && x >= hx && x < hx + hint.length()) {
            line.append(AnsiEscapes.DIM).append(hint.charAt(x - hx)).append(AnsiEscapes.RESET);
        } else {
            line.append(decorationAt(x, y));
        }
    }

    private void renderPausedScreen(StringBuilder line, int x, int y, int w, int h) {
        String text = "PAUSED";
        String hint = "Press P to Resume";
        int cx = w / 2;
        int cy = h / 2;
        int tx = cx - text.length() / 2;
        int hx = cx - hint.length() / 2;

        if (y == cy - 1 && x >= tx && x < tx + text.length()) {
            boolean bright = (sparkleTick % 4) < 2;
            String color = bright ? AnsiEscapes.fg256(255, 200, 0) : AnsiEscapes.fg256(180, 140, 0);
            line.append(AnsiEscapes.BOLD).append(color).append(text.charAt(x - tx)).append(AnsiEscapes.RESET);
        } else if (y == cy + 1 && x >= hx && x < hx + hint.length()) {
            line.append(AnsiEscapes.DIM).append(hint.charAt(x - hx)).append(AnsiEscapes.RESET);
        } else {
            // 半透明背景效果：显示蛇但变暗
            String cell = renderPlayingCell(x, y);
            if (cell.equals(" ")) {
                line.append(decorationAt(x, y));
            } else {
                line.append(AnsiEscapes.DIM).append(cell).append(AnsiEscapes.RESET);
            }
        }
    }

    private void renderGameOverScreen(StringBuilder line, int x, int y, int w, int h) {
        gameOverTick++;
        String text1 = "GAME OVER";
        String text2 = "Score: " + score;
        String text3 = newHighScore ? "*** NEW HIGH SCORE! ***" : "Best: " + getBestScore();
        String text4 = "Press R to Restart";
        int cx = w / 2;
        int cy = h / 2;
        int t1x = cx - text1.length() / 2;
        int t2x = cx - text2.length() / 2;
        int t3x = cx - text3.length() / 2;
        int t4x = cx - text4.length() / 2;

        boolean flash = (gameOverTick % 8) < 4;

        if (y == cy - 2 && x >= t1x && x < t1x + text1.length()) {
            String color = flash ? AnsiEscapes.fg256(255, 50, 50) : AnsiEscapes.fg256(180, 30, 30);
            line.append(AnsiEscapes.BOLD).append(color).append(text1.charAt(x - t1x)).append(AnsiEscapes.RESET);
        } else if (y == cy && x >= t2x && x < t2x + text2.length()) {
            line.append(AnsiEscapes.fg256(255, 255, 100)).append(text2.charAt(x - t2x)).append(AnsiEscapes.RESET);
        } else if (y == cy + 1 && x >= t3x && x < t3x + text3.length()) {
            if (newHighScore) {
                String color = flash ? AnsiEscapes.fg256(255, 215, 0) : AnsiEscapes.fg256(200, 170, 0);
                line.append(AnsiEscapes.BOLD).append(color).append(text3.charAt(x - t3x)).append(AnsiEscapes.RESET);
            } else {
                line.append(AnsiEscapes.fg256(150, 150, 150)).append(text3.charAt(x - t3x)).append(AnsiEscapes.RESET);
            }
        } else if (y == cy + 3 && x >= t4x && x < t4x + text4.length()) {
            line.append(AnsiEscapes.DIM).append(text4.charAt(x - t4x)).append(AnsiEscapes.RESET);
        } else {
            line.append(decorationAt(x, y));
        }
    }

    private void renderPlaying(StringBuilder line, int x, int y) {
        String cell = renderPlayingCell(x, y);
        if (cell.equals(" ")) {
            line.append(decorationAt(x, y));
        } else {
            line.append(cell);
        }
    }

    private String renderPlayingCell(int x, int y) {
        // 蛇
        for (int i = 0; i < snake.size(); i++) {
            int[] seg = snake.get(i);
            if (seg[0] == x && seg[1] == y) {
                if (i == 0) {
                    return renderSnakeHead();
                } else {
                    int brightness = Math.max(60, 240 - (i * 10));
                    return AnsiEscapes.fg256(0, brightness, 0) + "o" + AnsiEscapes.RESET;
                }
            }
        }
        // 食物
        for (Food f : foods) {
            if (f.x == x && f.y == y) {
                return f.render(sparkleTick);
            }
        }
        return " ";
    }

    private String renderSnakeHead() {
        char headChar = switch (dirX + "," + dirY) {
            case "0,-1" -> '^';
            case "0,1" -> 'v';
            case "-1,0" -> '<';
            case "1,0" -> '>';
            default -> '@';
        };
        return AnsiEscapes.BOLD + AnsiEscapes.fg256(0, 255, 100) + headChar + AnsiEscapes.RESET;
    }

    private String decorationAt(int x, int y) {
        for (int[] d : decorations) {
            if (d[0] == x && d[1] == y) {
                return AnsiEscapes.fg256(40, 80, 40) + "." + AnsiEscapes.RESET;
            }
        }
        return " ";
    }

    private void generateDecorations() {
        decorations.clear();
        if (gameInnerW < 8 || gameInnerH < 8) return;
        int count = (gameInnerW * gameInnerH) / 60;
        for (int i = 0; i < count; i++) {
            int x = rand.nextInt(Math.max(1, gameInnerW - 2)) + 1;
            int y = rand.nextInt(Math.max(1, gameInnerH - 2)) + 1;
            if (!isSnakeAt(x, y) && !isFoodAt(x, y)) {
                decorations.add(new int[]{x, y});
            }
        }
    }

    private String getInfoLine(int row, int width) {
        String line = switch (row) {
            case 0 -> AnsiEscapes.BOLD + "Score" + AnsiEscapes.RESET;
            case 1 -> String.valueOf(score);
            case 2 -> "";
            case 3 -> AnsiEscapes.BOLD + "Level" + AnsiEscapes.RESET;
            case 4 -> String.valueOf(level);
            case 5 -> "";
            case 6 -> AnsiEscapes.BOLD + "Best" + AnsiEscapes.RESET;
            case 7 -> String.valueOf(getBestScore());
            case 8 -> "";
            case 9 -> AnsiEscapes.BOLD + "Speed" + AnsiEscapes.RESET;
            case 10 -> getSpeedLabel() + " (" + ticksPerMove + ")";
            case 11 -> "";
            case 12 -> AnsiEscapes.BOLD + "Length" + AnsiEscapes.RESET;
            case 13 -> String.valueOf(snakeLength);
            case 14 -> "";
            case 15 -> AnsiEscapes.BOLD + "Wall" + AnsiEscapes.RESET;
            case 16 -> wallMode ? AnsiEscapes.RED + "DEATH" + AnsiEscapes.RESET : AnsiEscapes.GREEN + "WRAP" + AnsiEscapes.RESET;
            case 17 -> "";
            case 18 -> AnsiEscapes.DIM + "Controls" + AnsiEscapes.RESET;
            case 19 -> "^v<> Move";
            case 20 -> "P Start/Pause";
            case 21 -> "+/- Speed";
            case 22 -> "W WallMode";
            case 23 -> "R Restart";
            case 24 -> "Q Quit";
            default -> "";
        };
        int dw = AnsiUtils.displayWidth(line);
        if (dw > width) return AnsiUtils.truncateToWidth(line, width);
        return line;
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        switch (key) {
            case KeyResolver.KEY_UP, 'k' -> {
                if (gameState == STATE_GAMEOVER) return true;
                if (nextDirY != 1) { nextDirX = 0; nextDirY = -1; }
                if (gameState == STATE_PLAYING) { tickCount++; if (tickCount >= ticksPerMove) { tickCount = 0; step(); } }
                maybeStartFromIdle();
                return true;
            }
            case KeyResolver.KEY_DOWN, 'j' -> {
                if (gameState == STATE_GAMEOVER) return true;
                if (nextDirY != -1) { nextDirX = 0; nextDirY = 1; }
                if (gameState == STATE_PLAYING) { tickCount++; if (tickCount >= ticksPerMove) { tickCount = 0; step(); } }
                maybeStartFromIdle();
                return true;
            }
            case KeyResolver.KEY_LEFT, 'h' -> {
                if (gameState == STATE_GAMEOVER) return true;
                if (nextDirX != 1) { nextDirX = -1; nextDirY = 0; }
                if (gameState == STATE_PLAYING) { tickCount++; if (tickCount >= ticksPerMove) { tickCount = 0; step(); } }
                maybeStartFromIdle();
                return true;
            }
            case KeyResolver.KEY_RIGHT, 'l' -> {
                if (gameState == STATE_GAMEOVER) return true;
                if (nextDirX != -1) { nextDirX = 1; nextDirY = 0; }
                if (gameState == STATE_PLAYING) { tickCount++; if (tickCount >= ticksPerMove) { tickCount = 0; step(); } }
                maybeStartFromIdle();
                return true;
            }
            case 'P', 'p' -> {
                if (gameState == STATE_IDLE || gameState == STATE_PAUSED) {
                    if (snake.isEmpty()) resetGame();
                    gameState = STATE_PLAYING;
                } else if (gameState == STATE_PLAYING) {
                    gameState = STATE_PAUSED;
                }
                return true;
            }
            case 'R', 'r' -> {
                dirX = 1; dirY = 0; nextDirX = 1; nextDirY = 0;
                resetGame();
                return true;
            }
            case '+' -> {
                if (ticksPerMove > 1) { ticksPerMove--; tickCount = 0; markDirty(); }
                return true;
            }
            case '-' -> {
                if (ticksPerMove < 15) { ticksPerMove++; tickCount = 0; markDirty(); }
                return true;
            }
            case 'W', 'w' -> {
                wallMode = !wallMode;
                markDirty();
                return true;
            }
            case 'T', 't' -> { nextTheme(); return true; }
            case 'q', 'Q', 27 -> { stop(); return true; }
        }
        return super.handleGlobalKey(key);
    }

    private void maybeStartFromIdle() {
        if (gameState == STATE_IDLE) {
            int savedNx = nextDirX;
            int savedNy = nextDirY;
            int savedDx = dirX;
            int savedDy = dirY;
            if (snake.isEmpty()) resetGame();
            // 恢复用户在 resetGame 前按下的方向
            dirX = savedDx;
            dirY = savedDy;
            nextDirX = savedNx;
            nextDirY = savedNy;
            gameState = STATE_PLAYING;
        }
    }

    @Override
    protected void dispatchKey(int key) {}

    @Override
    protected void onAnimationTick() {
        if (gameState != STATE_PLAYING) return;
        tickCount++;
        if (tickCount >= ticksPerMove) {
            tickCount = 0;
            step();
        }
    }

    private void step() {
        dirX = nextDirX;
        dirY = nextDirY;

        int[] head = snake.get(0);
        int newX = head[0] + dirX;
        int newY = head[1] + dirY;

        // 撞墙/穿墙
        if (wallMode) {
            if (newX < 1 || newX >= gameInnerW - 1 || newY < 1 || newY >= gameInnerH - 1) {
                gameState = STATE_GAMEOVER;
                checkHighScore();
                return;
            }
        } else {
            if (newX < 1) newX = gameInnerW - 2;
            else if (newX >= gameInnerW - 1) newX = 1;
            if (newY < 1) newY = gameInnerH - 2;
            else if (newY >= gameInnerH - 1) newY = 1;
        }

        // 撞自己
        for (int[] seg : snake) {
            if (seg[0] == newX && seg[1] == newY) {
                gameState = STATE_GAMEOVER;
                checkHighScore();
                return;
            }
        }

        snake.add(0, new int[]{newX, newY});

        // 吃食物
        boolean ate = false;
        for (int i = 0; i < foods.size(); i++) {
            Food f = foods.get(i);
            if (f.x == newX && f.y == newY) {
                ate = true;
                f.eat(this);
                foods.remove(i);
                spawnFood();
                // 有概率生成特殊食物
                if (rand.nextInt(8) == 0) spawnSpecialFood();
                break;
            }
        }

        if (!ate) {
            snake.remove(snake.size() - 1);
        } else {
            snakeLength = snake.size();
        }

        // 清理过期特殊食物
        foods.removeIf(f -> f.isExpired());
    }

    private void resetGame() {
        score = 0;
        level = 1;
        snakeLength = 4;
        foodsEaten = 0;
        tickCount = 0;
        ticksPerMove = 6;
        gameState = STATE_IDLE;
        gameOverTick = 0;
        newHighScore = false;
        snake.clear();
        foods.clear();
        int cx = Math.max(3, gameInnerW / 2);
        int cy = Math.max(3, gameInnerH / 2);
        for (int i = 0; i < snakeLength; i++) {
            snake.add(new int[]{cx - i, cy});
        }
        dirX = 1; dirY = 0; nextDirX = 1; nextDirY = 0;
        generateDecorations();
        spawnFood();
        spawnFood();
        spawnFood();
    }

    private void spawnFood() {
        if (gameInnerW <= 2 || gameInnerH <= 2) return;
        int x, y;
        int attempts = 0;
        do {
            x = rand.nextInt(Math.max(1, gameInnerW - 2)) + 1;
            y = rand.nextInt(Math.max(1, gameInnerH - 2)) + 1;
            attempts++;
        } while ((isSnakeAt(x, y) || isFoodAt(x, y)) && attempts < 100);
        foods.add(new Food(x, y, Food.TYPE_NORMAL));
    }

    private void spawnSpecialFood() {
        if (gameInnerW <= 2 || gameInnerH <= 2) return;
        int x, y;
        int attempts = 0;
        do {
            x = rand.nextInt(Math.max(1, gameInnerW - 2)) + 1;
            y = rand.nextInt(Math.max(1, gameInnerH - 2)) + 1;
            attempts++;
        } while ((isSnakeAt(x, y) || isFoodAt(x, y)) && attempts < 100);
        int type = rand.nextInt(2) == 0 ? Food.TYPE_GOLD : Food.TYPE_SLOW;
        foods.add(new Food(x, y, type));
    }

    private boolean isSnakeAt(int x, int y) {
        for (int[] seg : snake) {
            if (seg[0] == x && seg[1] == y) return true;
        }
        return false;
    }

    private boolean isFoodAt(int x, int y) {
        for (Food f : foods) {
            if (f.x == x && f.y == y) return true;
        }
        return false;
    }

    // 食物类
    private static class Food {
        static final int TYPE_NORMAL = 0;
        static final int TYPE_GOLD = 1;
        static final int TYPE_SLOW = 2;

        int x, y;
        int type;
        int spawnTick;

        Food(int x, int y, int type) {
            this.x = x;
            this.y = y;
            this.type = type;
            this.spawnTick = 0;
        }

        String render(int tick) {
            return switch (type) {
                case TYPE_NORMAL -> {
                    boolean bright = (tick % 4) < 2;
                    String color = bright ? AnsiEscapes.fg256(255, 100, 100) : AnsiEscapes.fg256(200, 60, 60);
                    yield color + "*" + AnsiEscapes.RESET;
                }
                case TYPE_GOLD -> {
                    boolean bright = (tick % 3) == 0;
                    String color = bright ? AnsiEscapes.fg256(255, 215, 0) : AnsiEscapes.fg256(200, 170, 0);
                    yield AnsiEscapes.BOLD + color + "@" + AnsiEscapes.RESET;
                }
                case TYPE_SLOW -> {
                    boolean bright = (tick % 4) < 2;
                    String color = bright ? AnsiEscapes.fg256(100, 150, 255) : AnsiEscapes.fg256(60, 100, 200);
                    yield color + "~" + AnsiEscapes.RESET;
                }
                default -> "*";
            };
        }

        void eat(SnakeApp app) {
            switch (type) {
                case TYPE_NORMAL -> {
                    app.score += 10 * app.level;
                    app.foodsEaten++;
                }
                case TYPE_GOLD -> {
                    app.score += 50 * app.level;
                    app.foodsEaten += 2;
                }
                case TYPE_SLOW -> {
                    app.score += 5 * app.level;
                    app.ticksPerMove = Math.min(15, app.ticksPerMove + 2);
                }
            }
            if (app.foodsEaten % 5 == 0) {
                app.level++;
                if (app.ticksPerMove > 2) app.ticksPerMove--;
            }
        }

        boolean isExpired() {
            if (type == TYPE_NORMAL) return false;
            spawnTick++;
            return spawnTick > 80; // 特殊食物存在约4秒
        }
    }

    private static class ScoreEntry {
        String player;
        int score;
        String date;
        int level;

        ScoreEntry(String player, int score, String date, int level) {
            this.player = player;
            this.score = score;
            this.date = date;
            this.level = level;
        }
    }

    public static void main(String[] args) {
        new CliApplication() {
            @Override
            protected String getAppName() { return "CLI Snake"; }
            @Override
            protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
                return new SnakeApp();
            }
        }.run(args);
    }
}
