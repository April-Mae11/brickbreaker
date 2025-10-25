// File: BrickBreaker.java
// Brick Breaker with Levels, Endless Mode, Timer, Multi-hit and Unbreakable Bricks,
// and Power-ups with letters (E, S, L).
//
// Compile: javac BrickBreaker.java
// Run:     java BrickBreaker

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class BrickBreaker extends JFrame {
    public BrickBreaker() {
        setTitle("Brick Breaker - Levels & Endless");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        GamePanel panel = new GamePanel();
        add(panel);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BrickBreaker::new);
    }
}

class GamePanel extends JPanel implements ActionListener, KeyListener {
    // Screen
    private static final int PREF_W = 800;
    private static final int PREF_H = 620;

    // Game objects
    private Paddle paddle;
    private Ball ball;
    private List<Brick> bricks;
    private List<PowerUp> powerUps;

    // Game state
    private Timer gameTimer;
    private boolean leftPressed = false;
    private boolean rightPressed = false;
    private boolean paused = false;
    private boolean gameOver = false;
    private boolean levelCleared = false;
    private boolean endlessMode = false; // toggles after built-in levels
    private int score = 0;
    private int lives = 3;

    // Levels
    private int currentLevel = 1;
    private static final int BUILT_IN_LEVELS = 5;

    // Timing
    private long elapsedMillis = 0; // accumulated play time (ms)
    private long lastTickTime = 0;  // used to compute delta while running

    // Settings
    private static final int TIMER_DELAY = 12; // ms per tick ~83 FPS
    private final Random random = new Random();

    public GamePanel() {
        setPreferredSize(new Dimension(PREF_W, PREF_H));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
        initGame();
        gameTimer = new Timer(TIMER_DELAY, this);
        gameTimer.start();
    }

    private void initGame() {
        paddle = new Paddle((PREF_W - Paddle.BASE_WIDTH) / 2, PREF_H - 80);
        ball = new Ball(PREF_W / 2 - Ball.SIZE / 2, PREF_H - 120);
        powerUps = new ArrayList<>();
        score = 0;
        lives = 3;
        currentLevel = 1;
        endlessMode = false;
        levelCleared = false;
        gameOver = false;
        paused = false;
        elapsedMillis = 0;
        lastTickTime = System.currentTimeMillis();
        createLevel(currentLevel);
    }

    private void createLevel(int level) {
        bricks = new ArrayList<>();
        // Layout parameters
        int cols = 10;
        int brickW = 60;
        int brickH = 24;
        int padding = 10;
        int topOffset = 60;
        int leftOffset = (PREF_W - (cols * (brickW + padding) - padding)) / 2;

        Color[] palette = {new Color(66, 133, 244), new Color(234, 67, 53),
                           new Color(251, 188, 5), new Color(52, 168, 83)};

        // For built-in levels we design patterns and increase toughness.
        if (level <= BUILT_IN_LEVELS) {
            int rows = 4 + (level - 1); // more rows as levels progress
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int x = leftOffset + c * (brickW + padding);
                    int y = topOffset + r * (brickH + padding);
                    // Determine brick type pattern
                    Brick.Type type = Brick.Type.NORMAL;
                    int hits = 1;
                    // Add some double-hit bricks as level increases
                    if (r == 0 && (c % 4 == 1)) {
                        type = Brick.Type.UNBREAKABLE; // top row sometimes unbreakable
                    } else if (level >= 3 && (r % 2 == 0) && (c % 3 == 0)) {
                        type = Brick.Type.DOUBLE;
                        hits = 2 + (level / 3); // scale hits a little
                    } else if (level >= 4 && (c % 7 == 0) && (r % 3 == 0)) {
                        type = Brick.Type.SPECIAL; // special bricks might drop guaranteed power-ups
                        hits = 1;
                    } else {
                        // occasionally tougher bricks
                        if (random.nextDouble() < (0.05 * level)) {
                            type = Brick.Type.DOUBLE;
                            hits = 2;
                        }
                    }
                    Color color = palette[r % palette.length];
                    bricks.add(new Brick(x, y, brickW, brickH, color, type, hits));
                }
            }
        } else {
            // Endless mode generator: random rows and occasional special/unbreakable bricks
            int rows = 4 + random.nextInt(3) + (level - BUILT_IN_LEVELS) / 5;
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    int x = leftOffset + c * (brickW + padding);
                    int y = topOffset + r * (brickH + padding);
                    Brick.Type type = Brick.Type.NORMAL;
                    int hits = 1;
                    double p = random.nextDouble();
                    if (p < 0.06) {
                        type = Brick.Type.UNBREAKABLE;
                    } else if (p < 0.18) {
                        type = Brick.Type.DOUBLE;
                        hits = 2 + random.nextInt(Math.min(3, level / 5 + 1));
                    } else if (p < 0.26) {
                        type = Brick.Type.SPECIAL;
                    }
                    Color color = palette[random.nextInt(palette.length)];
                    bricks.add(new Brick(x, y, brickW, brickH, color, type, hits));
                }
            }
        }
        // reset ball and paddle positions
        paddle.setX((PREF_W - paddle.getWidth()) / 2);
        paddle.setY(PREF_H - 80);
        ball.resetPosition(PREF_W / 2 - Ball.SIZE / 2, PREF_H - 120);
        powerUps.clear();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        // better rendering
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw HUD top
        drawHUD(g2);

        // Draw bricks
        for (Brick b : bricks) {
            if (!b.isDestroyed()) b.draw(g2);
        }

        // Draw power-ups
        for (PowerUp p : powerUps) p.draw(g2);

        // Draw paddle & ball
        paddle.draw(g2);
        ball.draw(g2);

        // Messages
        if (paused) {
            drawCenteredString(g2, "PAUSED - Press SPACE to resume", new Font("SansSerif", Font.BOLD, 28));
        } else if (gameOver) {
            drawCenteredString(g2, "GAME OVER - Press R to restart", new Font("SansSerif", Font.BOLD, 32));
        } else if (levelCleared) {
            drawCenteredString(g2, "LEVEL CLEARED", new Font("SansSerif", Font.BOLD, 30));
            drawCenteredSub(g2, "Starting next level...", new Font("SansSerif", Font.PLAIN, 18));
        }

        g2.dispose();
    }

    private void drawHUD(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        // Score & Lives
        g2.drawString(String.format("Score: %06d", score), 12, 22);
        g2.drawString("Lives: " + lives, 12, 44);
        // Level and Mode
        String mode = endlessMode ? "ENDLESS" : "LEVEL";
        g2.drawString(mode + ": " + currentLevel, PREF_W / 2 - 40, 22);
        // Timer formatted mm:ss
        g2.drawString("Time: " + formatTime(elapsedMillis), PREF_W / 2 - 40, 44);

        // Controls on right
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        String ctrls = "Left/Right or A/D: Move   Space: Pause   Enter: Launch   R: Restart";
        int w = g2.getFontMetrics().stringWidth(ctrls);
        g2.drawString(ctrls, PREF_W - w - 12, 24);
    }

    private String formatTime(long ms) {
        long totalSeconds = ms / 1000;
        long mins = totalSeconds / 60;
        long secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    private void drawCenteredString(Graphics2D g2, String text, Font font) {
        FontMetrics metrics = g2.getFontMetrics(font);
        int x = (PREF_W - metrics.stringWidth(text)) / 2;
        int y = (PREF_H - metrics.getHeight()) / 2 + metrics.getAscent();
        g2.setFont(font);
        g2.setColor(Color.WHITE);
        g2.drawString(text, x, y);
    }

    private void drawCenteredSub(Graphics2D g2, String text, Font font) {
        FontMetrics metrics = g2.getFontMetrics(font);
        int x = (PREF_W - metrics.stringWidth(text)) / 2;
        int y = (PREF_H - metrics.getHeight()) / 2 + metrics.getAscent() + 40;
        g2.setFont(font);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString(text, x, y);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // handle timing
        long now = System.currentTimeMillis();
        if (!paused && !gameOver) {
            long delta = now - lastTickTime;
            if (delta > 0) elapsedMillis += delta;
        }
        lastTickTime = now;

        if (paused || gameOver) {
            repaint();
            return;
        }

        if (levelCleared) {
            // brief pause then advance
            levelCleared = false;
            currentLevel++;
            if (!endlessMode && currentLevel > BUILT_IN_LEVELS) {
                // enter endless
                endlessMode = true;
            }
            createLevel(currentLevel);
            repaint();
            return;
        }

        // Input
        if (leftPressed) paddle.move(-paddle.getSpeed(), 0, PREF_W);
        if (rightPressed) paddle.move(paddle.getSpeed(), 0, PREF_W);

        // Ball movement
        ball.move();

        // Wall collisions
        if (ball.getX() <= 0) {
            ball.setX(0);
            ball.reverseX();
        } else if (ball.getX() + Ball.SIZE >= PREF_W) {
            ball.setX(PREF_W - Ball.SIZE);
            ball.reverseX();
        }
        if (ball.getY() <= 0) {
            ball.setY(0);
            ball.reverseY();
        }

        // Paddle collision
        if (ball.getRect().intersects(paddle.getRect())) {
            // place ball above paddle and reflect
            ball.setY(paddle.getY() - Ball.SIZE - 1);
            ball.reverseY();

            // adjust angle based on hit position
            int paddleCenter = paddle.getX() + paddle.getWidth() / 2;
            int ballCenter = ball.getX() + Ball.SIZE / 2;
            int delta = ballCenter - paddleCenter; // negative => left
            double factor = 0.12;
            int newVelX = (int) (delta * factor);
            if (newVelX == 0) newVelX = (random.nextBoolean() ? -2 : 2);
            ball.setVelX(newVelX);
        }

        // Brick collisions: handle one brick per tick for stability
        for (Brick b : bricks) {
            if (!b.isDestroyed() && ball.getRect().intersects(b.getRect())) {
                boolean destroyedNow = b.hit();
                // score depends on type/hits
                int points = 50;
                if (b.getType() == Brick.Type.DOUBLE) points = 100;
                if (b.getType() == Brick.Type.UNBREAKABLE) points = 0;
                if (b.getType() == Brick.Type.SPECIAL) points = 150;
                score += points;

                // collision side detection (approx)
                Rectangle ballR = ball.getRect();
                Rectangle brickR = b.getRect();
                int overlapLeft = ballR.x + ballR.width - brickR.x;
                int overlapRight = brickR.x + brickR.width - ballR.x;
                int overlapTop = ballR.y + ballR.height - brickR.y;
                int overlapBottom = brickR.y + brickR.height - ballR.y;
                int minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

                if (minOverlap == overlapLeft || minOverlap == overlapRight) {
                    ball.reverseX();
                } else {
                    ball.reverseY();
                }

                // If brick destroyed now, chance to drop power-up (special bricks drop guaranteed)
                if (destroyedNow) {
                    double dropChance = b.getType() == Brick.Type.SPECIAL ? 1.0 : 0.22;
                    if (random.nextDouble() < dropChance) {
                        PowerUp.Type ptype = PowerUp.Type.values()[random.nextInt(PowerUp.Type.values().length)];
                        // spawn centered on brick
                        powerUps.add(new PowerUp(brickR.x + brickR.width / 2 - PowerUp.SIZE / 2, brickR.y + brickR.height, ptype));
                    }
                }

                break; // only one brick collision per tick
            }
        }

        // Move power-ups
        Iterator<PowerUp> it = powerUps.iterator();
        while (it.hasNext()) {
            PowerUp p = it.next();
            p.move();
            if (p.getY() > PREF_H) {
                it.remove();
                continue;
            }
            if (p.getRect().intersects(paddle.getRect())) {
                applyPowerUp(p);
                it.remove();
            }
        }

        // Ball lost below screen
        if (ball.getY() > PREF_H) {
            lives--;
            if (lives <= 0) {
                gameOver = true;
            } else {
                // reset ball and paddle but keep elapsed time and score
                paddle.setX((PREF_W - paddle.getWidth()) / 2);
                paddle.setY(PREF_H - 80);
                ball.resetPosition(PREF_W / 2 - Ball.SIZE / 2, PREF_H - 120);
            }
        }

        // Check win: all non-unbreakable bricks destroyed
        boolean anyLeft = false;
        for (Brick b : bricks) {
            if (!b.isDestroyed() && b.getType() != Brick.Type.UNBREAKABLE) {
                anyLeft = true;
                break;
            }
        }
        if (!anyLeft) {
            levelCleared = true;
        }

        repaint();
    }

    private void applyPowerUp(PowerUp p) {
        switch (p.getType()) {
            case EXPAND -> {
                paddle.setWidth(Paddle.BASE_WIDTH + 50);
                // revert after 8 seconds
                new javax.swing.Timer(8000, e -> paddle.setWidth(Paddle.BASE_WIDTH)).start();
            }
            case SHRINK -> {
                paddle.setWidth(Paddle.BASE_WIDTH - 30);
                new javax.swing.Timer(8000, e -> paddle.setWidth(Paddle.BASE_WIDTH)).start();
            }
            case LIFE -> {
                lives++;
            }
        }
    }

    // KeyListener
    @Override
    public void keyPressed(KeyEvent e) {
        int kc = e.getKeyCode();
        if (kc == KeyEvent.VK_LEFT || kc == KeyEvent.VK_A) leftPressed = true;
        if (kc == KeyEvent.VK_RIGHT || kc == KeyEvent.VK_D) rightPressed = true;
        if (kc == KeyEvent.VK_SPACE) {
            if (!gameOver) {
                paused = !paused;
                // avoid time drift
                lastTickTime = System.currentTimeMillis();
            }
        }
        if (kc == KeyEvent.VK_R) {
            initGame();
        }
        if (kc == KeyEvent.VK_ENTER) {
            if (ball.isStopped()) ball.launch();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int kc = e.getKeyCode();
        if (kc == KeyEvent.VK_LEFT || kc == KeyEvent.VK_A) leftPressed = false;
        if (kc == KeyEvent.VK_RIGHT || kc == KeyEvent.VK_D) rightPressed = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    // --- Inner classes ---

    static class Paddle {
        public static final int BASE_WIDTH = 110;
        public static final int HEIGHT = 14;
        private int x, y;
        private int width = BASE_WIDTH;
        private final int speed = 8;

        public Paddle(int x, int y) { this.x = x; this.y = y; }

        public void draw(Graphics2D g2) {
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, y, width, HEIGHT, 10, 10);
        }

        public void move(int dx, int dy, int panelWidth) {
            x += dx;
            if (x < 4) x = 4;
            if (x + width > panelWidth - 4) x = panelWidth - 4 - width;
        }

        public Rectangle getRect() { return new Rectangle(x, y, width, HEIGHT); }
        public int getX() { return x; }
        public int getY() { return y; }
        public void setX(int nx) { x = nx; }
        public void setY(int ny) { y = ny; }
        public int getSpeed() { return speed; }
        public int getWidth() { return width; }
        public void setWidth(int w) { width = Math.max(60, Math.min(220, w)); }
    }

    static class Ball {
        public static final int SIZE = 14;
        private int x, y;
        private int velX = 3;
        private int velY = -4;
        private boolean stopped = true;

        public Ball(int x, int y) { this.x = x; this.y = y; stopped = true; }

        public void draw(Graphics2D g2) {
            g2.setColor(Color.WHITE);
            g2.fillOval(x, y, SIZE, SIZE);
        }

        public void move() {
            if (stopped) return;
            x += velX;
            y += velY;
        }

        public Rectangle getRect() { return new Rectangle(x, y, SIZE, SIZE); }
        public int getX() { return x; }
        public int getY() { return y; }
        public void setX(int nx) { x = nx; }
        public void setY(int ny) { y = ny; }
        public void setVelX(int v) { velX = v; }
        public void setVelY(int v) { velY = v; }
        public int getVelX() { return velX; }
        public int getVelY() { return velY; }

        public void reverseX() { velX = -velX; }
        public void reverseY() { velY = -velY; }

        public void resetPosition(int nx, int ny) {
            x = nx; y = ny;
            velX = 3 + (new Random().nextInt(3) - 1); // small variation
            velY = -4 - new Random().nextInt(2);
            stopped = true;
        }

        public void launch() {
            if (stopped) {
                stopped = false;
                if (new Random().nextBoolean()) velX = Math.abs(velX);
                else velX = -Math.abs(velX);
                velY = -Math.abs(velY);
            }
        }

        public boolean isStopped() { return stopped; }
    }

    static class Brick {
        enum Type { NORMAL, DOUBLE, UNBREAKABLE, SPECIAL }

        private int x, y, w, h;
        private final Color color;
        private final Type type;
        private int hitsRemaining;
        private boolean destroyed = false;

        public Brick(int x, int y, int w, int h, Color color, Type type, int hits) {
            this.x = x; this.y = y; this.w = w; this.h = h;
            this.color = color;
            this.type = type;
            if (type == Type.UNBREAKABLE) this.hitsRemaining = Integer.MAX_VALUE;
            else this.hitsRemaining = Math.max(1, hits);
        }

        public void draw(Graphics2D g2) {
            if (destroyed) return;
            // base fill
            if (type == Type.UNBREAKABLE) {
                g2.setColor(Color.DARK_GRAY);
            } else {
                g2.setColor(color);
            }
            g2.fillRoundRect(x, y, w, h, 8, 8);

            // border
            g2.setColor(Color.BLACK);
            g2.drawRoundRect(x, y, w, h, 8, 8);

            // extra visuals: hits remaining or special marker
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            g2.setColor(Color.WHITE);
            if (type == Type.DOUBLE) {
                String s = String.valueOf(hitsRemaining);
                int sw = g2.getFontMetrics().stringWidth(s);
                g2.drawString(s, x + (w - sw) / 2, y + h / 2 + 6);
            } else if (type == Type.SPECIAL) {
                String s = "\u2665"; // small heart-ish symbol
                int sw = g2.getFontMetrics().stringWidth(s);
                g2.drawString(s, x + (w - sw) / 2, y + h / 2 + 6);
            } else if (type == Type.UNBREAKABLE) {
                String s = "##";
                int sw = g2.getFontMetrics().stringWidth(s);
                g2.drawString(s, x + (w - sw) / 2, y + h / 2 + 6);
            }
        }

        // returns true if destroyed by this hit
        public boolean hit() {
            if (destroyed || type == Type.UNBREAKABLE) return false;
            hitsRemaining--;
            if (hitsRemaining <= 0) {
                destroyed = true;
                return true;
            }
            return false;
        }

        public boolean isDestroyed() { return destroyed; }
        public Rectangle getRect() { return new Rectangle(x, y, w, h); }
        public Type getType() { return type; }
    }

    static class PowerUp {
        enum Type { EXPAND, SHRINK, LIFE }
        public static final int SIZE = 22;
        private int x, y;
        private final Type type;
        private final int speed = 3;
        private final Color color;
        private final String label;

        public PowerUp(int x, int y, Type t) {
            this.x = x;
            this.y = y;
            this.type = t;
            switch (t) {
                case EXPAND -> { color = new Color(46, 204, 113); label = "E"; }
                case SHRINK -> { color = new Color(231, 76, 60); label = "S"; }
                case LIFE -> { color = new Color(52, 152, 219); label = "L"; }
                default -> { color = Color.WHITE; label = "?"; }
            }
        }

        public void move() { y += speed; }

        public void draw(Graphics2D g2) {
            g2.setColor(color);
            g2.fillOval(x, y, SIZE, SIZE);
            // label letter
            g2.setColor(Color.WHITE);
            Font f = new Font("SansSerif", Font.BOLD, 14);
            g2.setFont(f);
            FontMetrics fm = g2.getFontMetrics(f);
            int sw = fm.stringWidth(label);
            int sh = fm.getAscent();
            g2.drawString(label, x + (SIZE - sw) / 2, y + (SIZE + sh) / 2 - 2);
            // small black outline
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawOval(x, y, SIZE, SIZE);
        }

        public Rectangle getRect() { return new Rectangle(x, y, SIZE, SIZE); }
        public int getY() { return y; }
        public Type getType() { return type; }
    }
}
