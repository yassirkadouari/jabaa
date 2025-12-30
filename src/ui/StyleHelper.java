package ui;

import javax.swing.*;
import java.awt.*;

public class StyleHelper {
    // iOS Light Mode Colors (Clean & Minimal)
    public static final Color PRIMARY_COLOR = new Color(0, 122, 255); // iOS Blue
    public static final Color BG_COLOR = new Color(242, 242, 247); // iOS System Background
    public static final Color CARD_BG = new Color(255, 255, 255); // Pure White Card
    public static final Color TEXT_COLOR = new Color(0, 0, 0); // Pure Black Text
    public static final Color SECONDARY_TEXT = new Color(142, 142, 147); // iOS Gray
    public static final Color BORDER_COLOR = new Color(209, 209, 214); // iOS Separator

    // Fonts - Using clean sans-serif
    public static final Font HEADER_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 28);
    public static final Font SUBHEADER_FONT = new Font("Segoe UI Semibold", Font.PLAIN, 18);
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 15);

    public static void applymodernStyle(JComponent comp) {
        comp.setFont(NORMAL_FONT);
        if (comp instanceof JButton) {
            JButton btn = (JButton) comp;
            btn.setBackground(PRIMARY_COLOR);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
            btn.setOpaque(true);
            btn.setBorderPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
    }

    public static JPanel createGlassPanel() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); // Keeping the roundness

                // Subtle border for Light Mode
                g2.setColor(BORDER_COLOR);
                g2.setStroke(new BasicStroke(0.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                g2.dispose();
            }
        };
        p.setBackground(CARD_BG);
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        return p;
    }

    public static void applyGradient(JPanel panel) {
        panel.setOpaque(false);
    }
}
