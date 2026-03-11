import java.awt.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;

public class UIStyle {

    /* =========================
       زرار دائري موحّد
       ========================= */
    public static void styleButton(JButton btn, Color bg, Color fg, int radius) {

        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);

        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(bg);
                g2.fillRoundRect(
                        0, 0,
                        c.getWidth(), c.getHeight(),
                        radius, radius
                );

                super.paint(g2, c);
                g2.dispose();
            }
        });
    }

    // بانل دائري (نفس البانل)
    // =========================
    public static void makePanelRounded(JPanel panel, Color bg, int radius) {

        panel.setOpaque(false);

        panel.setBorder(new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g,
                                    int x, int y, int width, int height) {

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(bg);
                g2.fillRoundRect(
                        x, y,
                        width - 1, height - 1,
                        radius, radius
                );

                g2.dispose();
            }
        });
    }
}
