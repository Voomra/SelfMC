package selfmc.ui;

import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class MatrixRainPanel extends JPanel {
    private final Random rnd = new Random();
    private int[] drops;
    private char[] chars;
    private int columns;
    private int fontSize = 16;
    private final Timer timer;
    private final String alphabet = "アイウエオカキクケコサシスセソタチツテトナニヌネノ0123456789ABCDEFZHSELFMC<>[]{}#$%*+-=01";

    public MatrixRainPanel() {
        setOpaque(false);
        setVisible(false);
        timer = new Timer(70, e -> step());
    }

    @Override
    public boolean contains(int x, int y) {
        return false; // don't block mouse events
    }

    public void start() {
        ensureSize();
        if (!timer.isRunning()) timer.start();
        setVisible(true);
        repaint();
    }

    public void stop() {
        timer.stop();
        setVisible(false);
    }

    private void ensureSize() {
        int w = Math.max(1, getWidth());
        columns = Math.max(1, w / fontSize);
        if (drops == null || drops.length != columns) {
            drops = new int[columns];
            chars = new char[columns * 40];
            for (int i = 0; i < columns; i++) {
                drops[i] = rnd.nextInt(40) - rnd.nextInt(40);
            }
            for (int i = 0; i < chars.length; i++) chars[i] = randomChar();
        }
    }

    private char randomChar() {
        return alphabet.charAt(rnd.nextInt(alphabet.length()));
    }

    private void step() {
        if (!isVisible()) return;
        ensureSize();
        // randomly change some chars
        for (int i = 0; i < Math.max(10, columns); i++) {
            int idx = rnd.nextInt(chars.length);
            chars[idx] = randomChar();
        }
        for (int i = 0; i < columns; i++) {
            if (rnd.nextInt(100) < 18) {
                drops[i]++;
            }
            int maxRows = Math.max(20, getHeight() / fontSize + 10);
            if (drops[i] > maxRows && rnd.nextInt(100) < 20) {
                drops[i] = -rnd.nextInt(20);
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (drops == null) ensureSize();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, fontSize));

        int h = getHeight();
        int rows = h / fontSize + 2;
        for (int col = 0; col < columns; col++) {
            int head = drops[col];
            // draw a tail
            int tail = 14;
            for (int t = 0; t < tail; t++) {
                int row = head - t;
                if (row < 0 || row > rows) continue;
                float alpha;
                if (t == 0) alpha = 0.35f; // head glow but subtle
                else alpha = Math.max(0f, 0.22f - (t * 0.015f));
                if (alpha <= 0) continue;
                Color c = t == 0 ? new Color(180, 255, 190, (int)(alpha * 255)) : new Color(0, 230, 118, Math.min(255, (int)(alpha * 255)));
                g2.setColor(c);
                char ch = chars[(col * 40 + (row % 40 + 40) % 40) % chars.length];
                g2.drawString(String.valueOf(ch), col * fontSize, row * fontSize);
            }
        }

        // subtle vignette
        g2.setColor(new Color(0, 20, 0, 25));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
