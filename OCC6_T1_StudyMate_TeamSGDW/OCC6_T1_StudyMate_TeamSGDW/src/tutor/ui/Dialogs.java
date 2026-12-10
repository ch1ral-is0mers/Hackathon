package tutor.ui;

import tutor.exception.LearningException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;

/**
 * Styled modal dialogs. The class name of the caught exception is printed in
 * the footer, so every screenshot of an error proves which custom exception
 * was thrown and caught.
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void error(Component parent, LearningException ex) {
        String type = ex.getClass().getSimpleName();
        MessageDialog dialog = new MessageDialog(SwingUtilities.getWindowAncestor(parent),
                "CampusCare", "Action blocked", ex.getMessage(),
                "Thrown and caught: tutor.exception." + type, true);
        dialog.setVisible(true);
    }

    public static void info(Component parent, String title, String message) {
        MessageDialog dialog = new MessageDialog(SwingUtilities.getWindowAncestor(parent),
                "CampusCare", title, message, null, false);
        dialog.setVisible(true);
    }

    /** Dialog used by the screenshot tool to capture a real error state. */
    public static MessageDialog buildErrorDialog(LearningException ex) {
        return new MessageDialog(null, "CampusCare", "Action blocked", ex.getMessage(),
                "Thrown and caught: tutor.exception." + ex.getClass().getSimpleName(), true);
    }

    /** Modal card with an icon, a headline, the message and an OK button. */
    public static final class MessageDialog extends JDialog {

        private static final long serialVersionUID = 1L;

        public MessageDialog(Window owner, String windowTitle, String headline, String message,
                String detail, boolean error) {
            super(owner, windowTitle, Dialog.ModalityType.APPLICATION_MODAL);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);

            JPanel root = new JPanel(new BorderLayout(16, 0));
            root.setBackground(Color.WHITE);
            root.setBorder(BorderFactory.createEmptyBorder(24, 26, 22, 26));

            JPanel iconWrap = new JPanel(new BorderLayout());
            iconWrap.setOpaque(false);
            iconWrap.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
            iconWrap.add(new StatusIcon(error), BorderLayout.NORTH);
            root.add(iconWrap, BorderLayout.WEST);

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel title = new JLabel(headline);
            title.setFont(new Font("Segoe UI", Font.BOLD, 17));
            title.setForeground(Theme.INK);
            text.add(title);
            text.add(Box.createVerticalStrut(8));
            JLabel body = new JLabel(Theme.html(message, 330));
            body.setFont(Theme.UI);
            body.setForeground(new Color(0x44576D));
            text.add(body);
            if (detail != null) {
                text.add(Box.createVerticalStrut(12));
                JLabel footer = new JLabel(detail);
                footer.setFont(new Font("Consolas", Font.PLAIN, 11));
                footer.setForeground(new Color(0x93A3B5));
                text.add(footer);
            }
            text.add(Box.createVerticalStrut(18));
            JPanel actions = new JPanel(new BorderLayout());
            actions.setOpaque(false);
            FlatButton ok = new FlatButton("OK", FlatButton.Kind.PRIMARY);
            ok.setPreferredSize(new Dimension(96, 38));
            ok.addActionListener(e -> dispose());
            actions.add(ok, BorderLayout.EAST);
            text.add(actions);
            root.add(text, BorderLayout.CENTER);

            setContentPane(root);
            pack();
            setSize(Math.max(getWidth(), 520), getHeight());
            setResizable(false);
            setLocationRelativeTo(owner);
            validate();
        }

        private static String escape(String text) {
            if (text == null) {
                return "";
            }
            return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    /** Round red (error) or blue (info) badge with a glyph. */
    private static final class StatusIcon extends JComponent {

        private static final long serialVersionUID = 1L;
        private final boolean error;

        private StatusIcon(boolean error) {
            this.error = error;
            setPreferredSize(new Dimension(44, 44));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(error ? Theme.DANGER_SOFT : Theme.ACCENT_SOFT);
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(error ? Theme.DANGER : Theme.ACCENT);
            g2.setStroke(new java.awt.BasicStroke(2f));
            if (error) {
                g2.drawLine(22, 15, 22, 26);
                g2.fillOval(20, 30, 4, 4);
            } else {
                g2.fillOval(20, 14, 4, 4);
                g2.drawLine(22, 21, 22, 31);
            }
            g2.dispose();
        }
    }
}
