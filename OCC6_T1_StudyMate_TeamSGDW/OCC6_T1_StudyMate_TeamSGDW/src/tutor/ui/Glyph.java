package tutor.ui;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

/** Tiny vector icons so the app does not depend on image files. */
public class Glyph implements Icon {

    public enum Kind {
        DASHBOARD, REQUESTS, ASSISTANT, SERVICES, REPORTS, DATA, SEARCH, PLUS, CHECK, ARROW,
        CLOCK, USER, BELL
    }

    private final Kind kind;
    private final int size;
    private Color color;

    public Glyph(Kind kind, int size, Color color) {
        this.kind = kind;
        this.size = size;
        this.color = color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component component, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(x, y);
        g2.scale(size / 18.0, size / 18.0);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (kind) {
            case DASHBOARD:
                g2.drawRoundRect(2, 2, 6, 6, 2, 2);
                g2.drawRoundRect(10, 2, 6, 6, 2, 2);
                g2.drawRoundRect(2, 10, 6, 6, 2, 2);
                g2.drawRoundRect(10, 10, 6, 6, 2, 2);
                break;
            case REQUESTS:
                for (int i = 0; i < 3; i++) {
                    int y0 = 3 + i * 5;
                    g2.drawLine(6, y0, 16, y0);
                    g2.fillRoundRect(2, y0 - 1, 2, 2, 2, 2);
                }
                break;
            case ASSISTANT:
                g2.drawRoundRect(2, 3, 14, 10, 4, 4);
                Path2D tail = new Path2D.Double();
                tail.moveTo(6, 13);
                tail.lineTo(6, 16.5);
                tail.lineTo(9.5, 13);
                g2.draw(tail);
                g2.fillOval(6, 7, 2, 2);
                g2.fillOval(9, 7, 2, 2);
                g2.fillOval(12, 7, 2, 2);
                break;
            case SERVICES:
                g2.drawRect(3, 4, 12, 12);
                g2.drawLine(3, 8, 15, 8);
                g2.drawRect(6, 10, 2, 2);
                g2.drawRect(10, 10, 2, 2);
                g2.drawLine(5, 1, 13, 1);
                break;
            case REPORTS:
                g2.drawLine(2, 16, 16, 16);
                g2.drawRoundRect(3, 9, 3, 7, 1, 1);
                g2.drawRoundRect(8, 5, 3, 11, 1, 1);
                g2.drawRoundRect(13, 11, 3, 5, 1, 1);
                break;
            case DATA:
                Path2D doc = new Path2D.Double();
                doc.moveTo(4, 2);
                doc.lineTo(11, 2);
                doc.lineTo(15, 6);
                doc.lineTo(15, 16);
                doc.lineTo(4, 16);
                doc.closePath();
                g2.draw(doc);
                g2.drawLine(11, 2, 11, 6);
                g2.drawLine(11, 6, 15, 6);
                g2.drawLine(6, 10, 12, 10);
                g2.drawLine(6, 13, 12, 13);
                break;
            case SEARCH:
                g2.drawOval(3, 3, 9, 9);
                g2.drawLine(11, 11, 16, 16);
                break;
            case PLUS:
                g2.drawLine(9, 3, 9, 15);
                g2.drawLine(3, 9, 15, 9);
                break;
            case CHECK:
                Path2D check = new Path2D.Double();
                check.moveTo(3, 9);
                check.lineTo(7.5, 13.5);
                check.lineTo(15, 4.5);
                g2.draw(check);
                break;
            case ARROW:
                g2.drawLine(7, 3, 13, 9);
                g2.drawLine(13, 9, 7, 15);
                break;
            case CLOCK:
                g2.drawOval(2, 2, 14, 14);
                g2.drawLine(9, 5, 9, 9);
                g2.drawLine(9, 9, 12, 11);
                break;
            case USER:
                g2.drawOval(6, 2, 6, 6);
                g2.drawArc(3, 10, 12, 10, 0, 180);
                break;
            case BELL:
                g2.drawArc(4, 3, 10, 10, 0, 180);
                g2.drawLine(4, 8, 4, 13);
                g2.drawLine(14, 8, 14, 13);
                g2.drawLine(2, 13, 16, 13);
                g2.drawOval(7, 14, 4, 3);
                break;
            default:
                break;
        }
        g2.dispose();
    }
}
