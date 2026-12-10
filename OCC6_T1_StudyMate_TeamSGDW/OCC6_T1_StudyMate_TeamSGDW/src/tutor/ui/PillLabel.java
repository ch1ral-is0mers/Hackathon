package tutor.ui;

import javax.swing.JLabel;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** A small rounded label, used for status/priority badges and chat metadata. */
public class PillLabel extends JLabel {

    private static final long serialVersionUID = 1L;

    private Color pillColor;

    public PillLabel(String text, Color foreground, Color pillColor) {
        super(text);
        this.pillColor = pillColor;
        setOpaque(false);
        setFont(Theme.SMALL_BOLD);
        setForeground(foreground);
        setBorder(new EmptyBorder(4, 10, 4, 10));
    }

    public void setPillColor(Color color) {
        this.pillColor = color;
    }

    public Color getPillColor() {
        return pillColor;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (isOpaque()) {
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.setColor(pillColor);
        g2.fillRoundRect(2, 3, getWidth() - 5, getHeight() - 7, getHeight() - 6, getHeight() - 6);
        g2.dispose();
        super.paintComponent(g);
    }
}
