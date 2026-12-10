package tutor.ui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Flat button painted by hand so the colours look the same on every screen.
 * JButton's model supplies the hover and pressed states.
 */
public class FlatButton extends JButton {

    private static final long serialVersionUID = 1L;

    public enum Kind {
        PRIMARY, GHOST, DARK, DANGER, SOFT
    }

    private Kind kind;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.UI_BOLD);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(9, 16, 9, 16));
        setForeground(foregroundFor(kind));
    }

    public Kind getKind() {
        return kind;
    }

    /** Lets a button act as a selected/unselected toggle without being recreated. */
    public void setKind(Kind kind) {
        this.kind = kind;
        setForeground(foregroundFor(kind));
        repaint();
    }

    private static Color foregroundFor(Kind kind) {
        if (kind == Kind.PRIMARY || kind == Kind.DARK || kind == Kind.DANGER) {
            return Color.WHITE;
        }
        if (kind == Kind.SOFT) {
            return Theme.ACCENT_DARK;
        }
        return Theme.INK;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth();
        int height = getHeight();
        Color background;
        switch (kind) {
            case PRIMARY:
                background = Theme.ACCENT;
                break;
            case DARK:
                background = Theme.NAVY;
                break;
            case DANGER:
                background = Theme.DANGER;
                break;
            case SOFT:
                background = Theme.ACCENT_SOFT;
                break;
            default:
                background = Color.WHITE;
                break;
        }
        if (getModel().isPressed()) {
            background = background.darker();
        } else if (getModel().isRollover()) {
            background = kind == Kind.GHOST || kind == Kind.SOFT
                    ? new Color(0xEFF4FD) : background.brighter();
        }
        if (kind == Kind.GHOST) {
            g2.setColor(Theme.LINE);
            g2.fillRoundRect(0, 0, width, height, 10, 10);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(1, 1, width - 2, height - 2, 9, 9);
            if (getModel().isRollover()) {
                g2.setColor(new Color(0xF3F7FE));
                g2.fillRoundRect(1, 1, width - 2, height - 2, 9, 9);
            }
        } else {
            g2.setColor(background);
            g2.fillRoundRect(0, 0, width, height, 10, 10);
        }
        g2.dispose();

        if (!isEnabled()) {
            Graphics2D ghost = (Graphics2D) g.create();
            ghost.setColor(new Color(255, 255, 255, 150));
            ghost.fillRoundRect(0, 0, width, height, 10, 10);
            ghost.dispose();
        }
        super.paintComponent(g);
    }

    /** Compact variant used in table toolbars and chat bubbles. */
    public FlatButton compact() {
        setFont(new Font("Segoe UI", Font.BOLD, 12));
        setBorder(new EmptyBorder(6, 12, 6, 12));
        return this;
    }
}
