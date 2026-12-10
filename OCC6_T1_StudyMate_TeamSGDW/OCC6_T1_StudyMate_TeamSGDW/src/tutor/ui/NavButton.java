package tutor.ui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Sidebar entry: dark background, icon, label and an accent stripe when active. */
public class NavButton extends JButton {

    private static final long serialVersionUID = 1L;

    private final Glyph icon;
    private boolean selected;

    public NavButton(String text, Glyph.Kind kind) {
        super(text);
        this.icon = new Glyph(kind, 18, new Color(0x9DB2C9));
        setIcon(icon);
        setIconTextGap(12);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setForeground(new Color(0xC7D6E6));
        setHorizontalAlignment(LEFT);
        setBorder(new EmptyBorder(0, 18, 0, 12));
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setRolloverEnabled(true);
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
        setForeground(selected ? Color.WHITE : new Color(0xC7D6E6));
        icon.setColor(selected ? Color.WHITE : new Color(0x9DB2C9));
        repaint();
    }

    public boolean isSelected() {
        return selected;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (selected) {
            g2.setColor(new Color(0x1B3C5D));
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 10, 10);
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(8, 6, 3, getHeight() - 12, 3, 3);
        } else if (getModel().isRollover()) {
            g2.setColor(new Color(0x162F4B));
            g2.fillRoundRect(8, 2, getWidth() - 16, getHeight() - 4, 10, 10);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
