package com.cli.sokoban;

import com.cli.tui.TuiApp;
import com.cli.tui.app.CliApplication;
import org.jline.terminal.Terminal;
import org.jline.utils.NonBlockingReader;
import com.cli.tui.component.*;
import com.cli.tui.core.AnsiEscapes;
import com.cli.tui.core.AnsiUtils;
import com.cli.tui.input.KeyResolver;
import com.cli.tui.theme.Color;
import com.cli.tui.theme.ThemeColors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * 推箱子游戏 - 真实完整实现（10关卡，精美画面）
 * 特性：10种风格地图、动态生成、胜利动画、关卡解锁、Undo、精美渲染
 */
public class SokobanApp extends TuiApp {

    private static final String[] LEVEL_NAMES = {
        "Classic", "Maze", "Open Space", "Rooms", "Dense",
        "Spiral", "Islands", "Cross", "Tunnel", "Castle"
    };
    private static final int MAX_LEVEL = LEVEL_NAMES.length;

    // 关卡解锁状态
    private boolean[] unlocked = new boolean[MAX_LEVEL];

    // 游戏状态
    private char[][] map;
    private int playerX, playerY;
    private int currentLevelIndex = 0;
    private int moves = 0;
    private int pushes = 0;
    private boolean levelComplete = false;
    private int mapW = 0, mapH = 0;
    private int winAnimTick = 0;

    // Undo 历史
    private List<GameState> history = new ArrayList<>();

    // 随机
    private Random rand = new Random();

    public SokobanApp() {
        super();
        colors = ThemeColors.defaultColors();
        // 默认解锁前3关
        unlocked[0] = true;
        unlocked[1] = true;
        unlocked[2] = true;
    }

    private void ensureMapGenerated(int w, int h) {
        if (map != null && mapW == w && mapH == h) return;
        generateMap(w, h, currentLevelIndex);
    }

    private void generateMap(int w, int h, int style) {
        if (w < 12) w = 12;
        if (h < 10) h = 10;
        mapW = w;
        mapH = h;
        map = new char[h][w];

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                map[y][x] = ' ';
            }
        }

        // 四周围墙
        for (int x = 0; x < w; x++) {
            map[0][x] = '#';
            map[h - 1][x] = '#';
        }
        for (int y = 0; y < h; y++) {
            map[y][0] = '#';
            map[y][w - 1] = '#';
        }

        long seed = style * 100000L + w * 1000L + h;
        Random r = new Random(seed);

        switch (style) {
            case 0 -> generateClassic(r, w, h);
            case 1 -> generateMaze(r, w, h);
            case 2 -> generateOpen(r, w, h);
            case 3 -> generateRooms(r, w, h);
            case 4 -> generateDense(r, w, h);
            case 5 -> generateSpiral(r, w, h);
            case 6 -> generateIslands(r, w, h);
            case 7 -> generateCross(r, w, h);
            case 8 -> generateTunnel(r, w, h);
            case 9 -> generateCastle(r, w, h);
        }

        int boxCount = Math.min(15, Math.max(3, (w * h) / 35));
        placeTargetsAndBoxes(r, w, h, boxCount);
        placePlayer(r, w, h);

        moves = 0;
        pushes = 0;
        levelComplete = false;
        winAnimTick = 0;
        history.clear();
        saveState();
    }

    // ===== 地图生成器 =====

    private void generateClassic(Random r, int w, int h) {
        int cx = w / 2, cy = h / 2;
        for (int x = 2; x < w - 2; x++) {
            if (r.nextInt(3) != 0 && x != cx) map[cy][x] = '#';
        }
        for (int y = 2; y < h - 2; y++) {
            if (r.nextInt(3) != 0 && y != cy) map[y][cx] = '#';
        }
        int extra = Math.min(25, (w * h) / 50);
        for (int i = 0; i < extra; i++) {
            int x = r.nextInt(w - 4) + 2;
            int y = r.nextInt(h - 4) + 2;
            if (map[y][x] == ' ') map[y][x] = '#';
        }
    }

    private void generateMaze(Random r, int w, int h) {
        for (int y = 3; y < h - 3; y += 2) {
            for (int x = 2; x < w - 2; x++) {
                if (r.nextInt(5) != 0) map[y][x] = '#';
            }
        }
        for (int x = 3; x < w - 3; x += 3) {
            for (int y = 2; y < h - 2; y++) {
                if (r.nextInt(5) != 0) map[y][x] = '#';
            }
        }
        int clearCount = Math.min(20, (w * h) / 40);
        for (int i = 0; i < clearCount; i++) {
            int x = r.nextInt(w - 4) + 2;
            int y = r.nextInt(h - 4) + 2;
            map[y][x] = ' ';
        }
    }

    private void generateOpen(Random r, int w, int h) {
        int rw = Math.max(3, w / 5);
        int rh = Math.max(3, h / 5);
        for (int x = 2; x < 2 + rw && x < w - 2; x++) map[2 + rh][x] = '#';
        for (int y = 2; y < 2 + rh && y < h - 2; y++) map[y][2 + rw] = '#';
        for (int x = w - 2 - rw; x < w - 2 && x > 2; x++) map[2 + rh][x] = '#';
        for (int y = 2; y < 2 + rh && y < h - 2; y++) map[y][w - 2 - rw] = '#';
        for (int x = 2; x < 2 + rw && x < w - 2; x++) map[h - 2 - rh][x] = '#';
        for (int y = h - 2 - rh; y < h - 2 && y > 2; y++) map[y][2 + rw] = '#';
        for (int i = 0; i < 6; i++) {
            int x = r.nextInt(w - 6) + 3;
            int y = r.nextInt(h - 6) + 3;
            if (map[y][x] == ' ') map[y][x] = '#';
        }
    }

    private void generateRooms(Random r, int w, int h) {
        int rx = w / 2, ry = h / 2;
        for (int y = 1; y < h - 1; y++) {
            if (r.nextInt(4) != 0 && y != ry) map[y][rx] = '#';
        }
        for (int x = 1; x < w - 1; x++) {
            if (r.nextInt(4) != 0 && x != rx) map[ry][x] = '#';
        }
        map[ry][rx] = ' ';
        map[ry][1] = ' ';
        map[ry][w - 2] = ' ';
        map[1][rx] = ' ';
        map[h - 2][rx] = ' ';
    }

    private void generateDense(Random r, int w, int h) {
        int count = (w * h) / 22;
        for (int i = 0; i < count; i++) {
            int x = r.nextInt(w - 4) + 2;
            int y = r.nextInt(h - 4) + 2;
            if (map[y][x] == ' ') map[y][x] = '#';
        }
    }

    private void generateSpiral(Random r, int w, int h) {
        int layers = Math.min(w, h) / 4;
        for (int l = 1; l < layers; l++) {
            for (int x = l; x < w - l; x++) {
                if (r.nextInt(3) != 0) map[l][x] = '#';
            }
            for (int y = l; y < h - l; y++) {
                if (r.nextInt(3) != 0) map[y][w - 1 - l] = '#';
            }
            for (int x = w - 1 - l; x >= l; x--) {
                if (r.nextInt(3) != 0) map[h - 1 - l][x] = '#';
            }
            for (int y = h - 1 - l; y >= l; y--) {
                if (r.nextInt(3) != 0) map[y][l] = '#';
            }
            // 留缺口
            map[l][w / 2] = ' ';
            map[h / 2][w - 1 - l] = ' ';
            map[h - 1 - l][w / 2] = ' ';
            map[h / 2][l] = ' ';
        }
    }

    private void generateIslands(Random r, int w, int h) {
        int islands = Math.min(8, (w * h) / 80);
        for (int i = 0; i < islands; i++) {
            int cx = r.nextInt(w - 6) + 3;
            int cy = r.nextInt(h - 6) + 3;
            int iw = r.nextInt(3) + 2;
            int ih = r.nextInt(3) + 2;
            for (int dy = -ih; dy <= ih; dy++) {
                for (int dx = -iw; dx <= iw; dx++) {
                    int nx = cx + dx, ny = cy + dy;
                    if (nx > 1 && nx < w - 2 && ny > 1 && ny < h - 2) {
                        if (r.nextInt(3) != 0) map[ny][nx] = '#';
                    }
                }
            }
        }
    }

    private void generateCross(Random r, int w, int h) {
        int cx = w / 2, cy = h / 2;
        for (int x = 2; x < w - 2; x++) {
            if (x != cx && r.nextInt(3) != 0) map[cy][x] = '#';
        }
        for (int y = 2; y < h - 2; y++) {
            if (y != cy && r.nextInt(3) != 0) map[y][cx] = '#';
        }
        // 对角线
        for (int i = 2; i < Math.min(w, h) - 2; i++) {
            if (r.nextInt(3) != 0) map[i][i] = '#';
            if (r.nextInt(3) != 0) map[i][w - 1 - i] = '#';
        }
    }

    private void generateTunnel(Random r, int w, int h) {
        // 水平隧道
        for (int y = h / 3; y < h * 2 / 3; y += 2) {
            for (int x = 2; x < w - 2; x++) {
                if (r.nextInt(4) == 0) map[y][x] = '#';
            }
        }
        // 垂直隧道
        for (int x = w / 3; x < w * 2 / 3; x += 2) {
            for (int y = 2; y < h - 2; y++) {
                if (r.nextInt(4) == 0) map[y][x] = '#';
            }
        }
    }

    private void generateCastle(Random r, int w, int h) {
        // 外城墙
        for (int x = 2; x < w - 2; x++) {
            map[2][x] = '#';
            map[h - 3][x] = '#';
        }
        for (int y = 2; y < h - 2; y++) {
            map[y][2] = '#';
            map[y][w - 3] = '#';
        }
        // 内城
        int iwx = w / 3, iwy = h / 3;
        for (int x = iwx; x < w - iwx; x++) {
            map[iwy][x] = '#';
            map[h - 1 - iwy][x] = '#';
        }
        for (int y = iwy; y < h - iwy; y++) {
            map[y][iwx] = '#';
            map[y][w - 1 - iwx] = '#';
        }
        // 门
        map[2][w / 2] = ' ';
        map[h - 3][w / 2] = ' ';
        map[h / 2][2] = ' ';
        map[h / 2][w - 3] = ' ';
        map[iwy][w / 2] = ' ';
        map[h - 1 - iwy][w / 2] = ' ';
    }

    private void placeTargetsAndBoxes(Random r, int w, int h, int count) {
        List<int[]> empty = new ArrayList<>();
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                if (map[y][x] == ' ') empty.add(new int[]{x, y});
            }
        }
        if (empty.isEmpty()) return;
        Collections.shuffle(empty, r);
        int targetCount = Math.min(count, empty.size());
        for (int i = 0; i < targetCount; i++) {
            int[] p = empty.get(i);
            map[p[1]][p[0]] = '.';
        }
        List<int[]> remaining = new ArrayList<>();
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                if (map[y][x] == ' ') remaining.add(new int[]{x, y});
            }
        }
        if (remaining.isEmpty()) return;
        Collections.shuffle(remaining, r);
        int boxCount = Math.min(targetCount, remaining.size());
        for (int i = 0; i < boxCount; i++) {
            int[] p = remaining.get(i);
            map[p[1]][p[0]] = '$';
        }
    }

    private void placePlayer(Random r, int w, int h) {
        List<int[]> empty = new ArrayList<>();
        for (int y = 1; y < h - 1; y++) {
            for (int x = 1; x < w - 1; x++) {
                if (map[y][x] == ' ') empty.add(new int[]{x, y});
            }
        }
        if (!empty.isEmpty()) {
            int[] p = empty.get(r.nextInt(empty.size()));
            playerX = p[0];
            playerY = p[1];
            map[playerY][playerX] = '@';
        }
    }

    private void saveState() {
        char[][] copy = new char[mapH][mapW];
        for (int y = 0; y < mapH; y++) {
            System.arraycopy(map[y], 0, copy[y], 0, mapW);
        }
        history.add(new GameState(copy, playerX, playerY));
        if (history.size() > 100) history.remove(0);
    }

    private void undo() {
        if (history.size() <= 1) return;
        history.remove(history.size() - 1);
        GameState prev = history.get(history.size() - 1);
        for (int y = 0; y < mapH; y++) {
            System.arraycopy(prev.map[y], 0, map[y], 0, mapW);
        }
        playerX = prev.px;
        playerY = prev.py;
        moves = Math.max(0, moves - 1);
        levelComplete = false;
        winAnimTick = 0;
    }

    private boolean inBounds(int x, int y) {
        return y >= 0 && y < mapH && x >= 0 && x < mapW;
    }

    private void movePlayer(int dx, int dy) {
        if (levelComplete) {
            // 通关后可以移动，但不再计数
        }
        int nx = playerX + dx;
        int ny = playerY + dy;
        if (!inBounds(nx, ny)) return;
        char target = map[ny][nx];
        if (target == '#') return;

        if (target == '$' || target == '*') {
            int bx = nx + dx;
            int by = ny + dy;
            if (!inBounds(bx, by)) return;
            char behind = map[by][bx];
            if (behind == '#' || behind == '$' || behind == '*') return;
            saveState();
            map[by][bx] = (behind == '.') ? '*' : '$';
            map[ny][nx] = (target == '*') ? '.' : ' ';
            map[playerY][playerX] = (map[playerY][playerX] == '+') ? '.' : ' ';
            playerX = nx;
            playerY = ny;
            map[playerY][playerX] = (map[playerY][playerX] == '.') ? '+' : '@';
            pushes++;
            moves++;
        } else {
            saveState();
            map[playerY][playerX] = (map[playerY][playerX] == '+') ? '.' : ' ';
            playerX = nx;
            playerY = ny;
            map[playerY][playerX] = (map[playerY][playerX] == '.') ? '+' : '@';
            moves++;
        }

        if (!levelComplete) checkWin();
    }

    private void checkWin() {
        for (int y = 0; y < mapH; y++) {
            for (int x = 0; x < mapW; x++) {
                if (map[y][x] == '.') return;
            }
        }
        levelComplete = true;
        // 解锁下一关
        if (currentLevelIndex + 1 < MAX_LEVEL) {
            unlocked[currentLevelIndex + 1] = true;
        }
    }

    private int countBoxesOnTarget() {
        int count = 0;
        for (int y = 0; y < mapH; y++) {
            for (int x = 0; x < mapW; x++) {
                if (map[y][x] == '*') count++;
            }
        }
        return count;
    }

    private int countTotalBoxes() {
        int count = 0;
        for (int y = 0; y < mapH; y++) {
            for (int x = 0; x < mapW; x++) {
                if (map[y][x] == '$' || map[y][x] == '*') count++;
            }
        }
        return count;
    }

    // 获取当前关卡主题色
    private Color getWallColor() {
        return switch (currentLevelIndex) {
            case 0 -> new Color(150, 150, 150); // Classic - 灰
            case 1 -> new Color(120, 100, 80);  // Maze - 棕
            case 2 -> new Color(100, 150, 100); // Open - 绿
            case 3 -> new Color(140, 120, 160); // Rooms - 紫
            case 4 -> new Color(80, 80, 80);    // Dense - 深灰
            case 5 -> new Color(160, 140, 100); // Spiral - 金棕
            case 6 -> new Color(80, 130, 160);  // Islands - 蓝
            case 7 -> new Color(160, 80, 80);   // Cross - 红
            case 8 -> new Color(100, 100, 120); // Tunnel - 深蓝灰
            case 9 -> new Color(140, 100, 60);  // Castle - 古铜
            default -> new Color(150, 150, 150);
        };
    }

    @Override
    protected void initLayout(int w, int h) {}

    @Override
    protected String render(int w, int h) {
        StringBuilder sb = new StringBuilder();
        String border = colors.borderFgAnsi();
        String reset = AnsiEscapes.RESET;

        int contentH = Math.max(3, h - 4);
        int infoW = Math.min(24, w / 5);
        int gameW = w - infoW - 3;
        int gameInnerW = Math.max(3, gameW - 2);
        int gameInnerH = Math.max(3, contentH - 2);

        ensureMapGenerated(gameInnerW, gameInnerH);
        if (levelComplete) winAnimTick++;

        // TitleBar
        String lockStatus = unlocked[currentLevelIndex] ? "" : AnsiEscapes.RED + "[LOCKED] " + AnsiEscapes.RESET;
        String completeMark = levelComplete ? AnsiEscapes.GREEN + "★ COMPLETE ★" + AnsiEscapes.RESET : "*";
        String titleContent = new TitleBar("Sokoban - " + LEVEL_NAMES[currentLevelIndex], w - 2)
            .setLeftInfo(lockStatus + completeMark)
            .setRightInfo("0-9:Level T=Theme Q=Quit | B=Border")
            .render();
        int titleDw = AnsiUtils.displayWidth(titleContent);
        sb.append(border).append(borderChars.topLeft()).append(borderChars.hLine(w - 2)).append(borderChars.topRight()).append(reset).append("\n");
        sb.append(border).append(borderChars.vertical()).append(reset).append(titleContent);
        if (titleDw < w - 2) sb.append(" ".repeat(w - 2 - titleDw));
        sb.append(border).append(borderChars.vertical()).append(reset).append("\n");
        sb.append(border).append(borderChars.bottomLeft()).append(borderChars.hLine(w - 2)).append(borderChars.bottomRight()).append(reset).append("\n");

        // 顶部边框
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
        int onTarget = countBoxesOnTarget();
        int total = countTotalBoxes();
        String rightText = levelComplete
            ? "0-9:Level | R:Restart | U:Undo | T:Theme | q:Quit"
            : "^v<>:Move | R:Restart | U:Undo | T:Theme | q:Quit";
        StatusBar statusBar = new StatusBar(w)
            .setLeftText("[Boxes: " + onTarget + "/" + total + "]")
            .setCenterText("Moves: " + moves + " | Pushes: " + pushes + " | Level: " + (currentLevelIndex + 1) + " | Bdr: " + currentBorderStyle.abbreviation())
            .setRightText(rightText);
        sb.append(statusBar.render());

        return sb.toString();
    }

    private String[] renderGameArea(int innerW, int innerH) {
        String[] lines = new String[innerH];
        int offsetY = Math.max(0, (innerH - mapH) / 2);
        int offsetX = Math.max(0, (innerW - mapW) / 2);
        Color wallColor = getWallColor();

        for (int y = 0; y < innerH; y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < innerW; x++) {
                int my = y - offsetY;
                int mx = x - offsetX;
                if (my >= 0 && my < mapH && mx >= 0 && mx < mapW) {
                    char c = map[my][mx];
                    line.append(renderCell(c, wallColor));
                } else {
                    line.append(" ");
                }
            }
            lines[y] = line.toString();
        }
        return lines;
    }

    private String renderCell(char c, Color wallColor) {
        boolean flash = levelComplete && (winAnimTick % 6) < 3;
        return switch (c) {
            case '#' -> wallColor.toFgAnsi() + "#" + AnsiEscapes.RESET;
            case '.' -> {
                // 目标点闪烁
                boolean dotFlash = (winAnimTick % 4) < 2;
                String color = dotFlash ? AnsiEscapes.fg256(120, 200, 120) : AnsiEscapes.fg256(80, 140, 80);
                yield color + "." + AnsiEscapes.RESET;
            }
            case '$' -> AnsiEscapes.fg256(200, 150, 50) + "$" + AnsiEscapes.RESET;
            case '@' -> AnsiEscapes.BOLD + AnsiEscapes.fg256(0, 255, 100) + "@" + AnsiEscapes.RESET;
            case '*' -> {
                // 到位的箱子发光
                String color = flash ? AnsiEscapes.fg256(255, 215, 0) : AnsiEscapes.fg256(220, 180, 0);
                yield AnsiEscapes.BOLD + color + "*" + AnsiEscapes.RESET;
            }
            case '+' -> {
                String color = flash ? AnsiEscapes.fg256(0, 255, 150) : AnsiEscapes.fg256(0, 200, 100);
                yield AnsiEscapes.BOLD + color + "+" + AnsiEscapes.RESET;
            }
            default -> String.valueOf(c);
        };
    }

    private String getInfoLine(int row, int width) {
        String line = switch (row) {
            case 0 -> AnsiEscapes.BOLD + "Style" + AnsiEscapes.RESET;
            case 1 -> LEVEL_NAMES[currentLevelIndex];
            case 2 -> {
                StringBuilder dots = new StringBuilder();
                for (int i = 0; i < MAX_LEVEL; i++) {
                    if (i == currentLevelIndex) dots.append(AnsiEscapes.BOLD).append(AnsiEscapes.fg256(0, 255, 100)).append("●").append(AnsiEscapes.RESET);
                    else if (unlocked[i]) dots.append(AnsiEscapes.fg256(100, 200, 100)).append("○").append(AnsiEscapes.RESET);
                    else dots.append(AnsiEscapes.fg256(80, 80, 80)).append("○").append(AnsiEscapes.RESET);
                }
                yield dots.toString();
            }
            case 3 -> "";
            case 4 -> AnsiEscapes.BOLD + "Moves" + AnsiEscapes.RESET;
            case 5 -> String.valueOf(moves);
            case 6 -> "";
            case 7 -> AnsiEscapes.BOLD + "Pushes" + AnsiEscapes.RESET;
            case 8 -> String.valueOf(pushes);
            case 9 -> "";
            case 10 -> AnsiEscapes.BOLD + "Boxes" + AnsiEscapes.RESET;
            case 11 -> countBoxesOnTarget() + "/" + countTotalBoxes();
            case 12 -> levelComplete ? AnsiEscapes.GREEN + "★ DONE! ★" + AnsiEscapes.RESET : "";
            case 13 -> "";
            case 14 -> AnsiEscapes.DIM + "Controls" + AnsiEscapes.RESET;
            case 15 -> "^v<> Move";
            case 16 -> "0-9 Level";
            case 17 -> "R Restart";
            case 18 -> "U Undo";
            case 19 -> "T Theme";
            case 20 -> "Q Quit";
            default -> "";
        };
        int dw = AnsiUtils.displayWidth(line);
        if (dw > width) return AnsiUtils.truncateToWidth(line, width);
        return line;
    }

    @Override
    protected boolean handleGlobalKey(int key) {
        switch (key) {
            case KeyResolver.KEY_UP, 'k' -> { movePlayer(0, -1); return true; }
            case KeyResolver.KEY_DOWN, 'j' -> { movePlayer(0, 1); return true; }
            case KeyResolver.KEY_LEFT, 'h' -> { movePlayer(-1, 0); return true; }
            case KeyResolver.KEY_RIGHT, 'l' -> { movePlayer(1, 0); return true; }
            case '0' -> { switchLevel(0); return true; }
            case '1' -> { switchLevel(1); return true; }
            case '2' -> { switchLevel(2); return true; }
            case '3' -> { switchLevel(3); return true; }
            case '4' -> { switchLevel(4); return true; }
            case '5' -> { switchLevel(5); return true; }
            case '6' -> { switchLevel(6); return true; }
            case '7' -> { switchLevel(7); return true; }
            case '8' -> { switchLevel(8); return true; }
            case '9' -> { switchLevel(9); return true; }
            case 'R', 'r' -> { generateMap(mapW, mapH, currentLevelIndex); return true; }
            case 'U', 'u' -> { undo(); return true; }
            case 'T', 't' -> { nextTheme(); return true; }
            case 'q', 'Q', 27 -> { stop(); return true; }
        }
        return super.handleGlobalKey(key);
    }

    private void switchLevel(int index) {
        if (index < 0 || index >= MAX_LEVEL) return;
        currentLevelIndex = index;
        map = null; // 强制重新生成
    }

    @Override
    protected void dispatchKey(int key) {}

    @Override
    protected void onAnimationTick() {
        if (levelComplete) {
            winAnimTick++;
            markDirty();
        }
    }

    private static class GameState {
        char[][] map;
        int px, py;
        GameState(char[][] map, int px, int py) {
            this.map = map;
            this.px = px;
            this.py = py;
        }
    }

    public static void main(String[] args) {
        new CliApplication() {
            @Override
            protected String getAppName() { return "CLI Sokoban"; }
            @Override
            protected TuiApp createTuiApp(Terminal terminal, NonBlockingReader reader) {
                return new SokobanApp();
            }
        }.run(args);
    }
}
