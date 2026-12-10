package tutor.ui;

import tutor.model.Difficulty;


import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** One place for colours, fonts and small factory helpers used by every screen. */
public final class Theme {

    public static final Color INK = new Color(0x17263B);
    public static final Color MUTED = new Color(0x68809B);
    public static final Color BG = new Color(0xF3F6FB);
    public static final Color CARD = Color.WHITE;
    public static final Color LINE = new Color(0xDFE7F2);
    public static final Color NAVY = new Color(0x10263F);
    public static final Color NAVY_SOFT = new Color(0x1B3C5D);
    public static final Color ACCENT = new Color(0x2F6FED);
    public static final Color ACCENT_DARK = new Color(0x2457BC);
    public static final Color ACCENT_SOFT = new Color(0xE8EFFD);
    public static final Color SUCCESS = new Color(0x178A5B);
    public static final Color SUCCESS_SOFT = new Color(0xE2F4EC);
    public static final Color WARN = new Color(0xB9720C);
    public static final Color WARN_SOFT = new Color(0xFDF0DC);
    public static final Color DANGER = new Color(0xC43D36);
    public static final Color DANGER_SOFT = new Color(0xFBE6E4);
    public static final Color CHIP = new Color(0xEDF2F9);

    public static final Font UI = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font UI_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font H1 = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font H2 = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font STAT = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font MONO = new Font("Consolas", Font.PLAIN, 12);

    private static final DateTimeFormatter PRETTY = DateTimeFormatter.ofPattern("dd MMM yyyy",
            Locale.ENGLISH);

    private Theme() {
    }

    public static void install() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // the cross platform look and feel is a fine fallback
        }
        UIManager.put("Label.font", UI);
        UIManager.put("Button.font", UI);
        UIManager.put("TextField.font", UI);
        UIManager.put("ComboBox.font", UI);
        UIManager.put("Table.font", UI);
        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.showGrid", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ToolTip.font", SMALL);
        UIManager.put("OptionPane.messageFont", UI);
        UIManager.put("Panel.background", BG);
    }

    public static JLabel text(String value, Font font, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JLabel heading(String value) {
        return text(value, H2, INK);
    }

    public static JLabel muted(String value) {
        return text(value, SMALL, MUTED);
    }

    public static RoundedPanel card() {
        RoundedPanel panel = new RoundedPanel(16, CARD, LINE);
        panel.setLayout(new java.awt.BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return panel;
    }

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(UI);
        field.setForeground(INK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(ACCENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE, 1, true),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return field;
    }

    public static JComboBox<String> combo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(UI);
        combo.setForeground(INK);
        combo.setBackground(Color.WHITE);
        combo.setFocusable(false);
        return combo;
    }

    public static JScrollPane scroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createLineBorder(LINE, 1, true));
        pane.getViewport().setBackground(Color.WHITE);
        pane.setBackground(Color.WHITE);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        return pane;
    }

    public static JScrollPane bareScroll(Component view) {
        JScrollPane pane = new JScrollPane(view);
        pane.setBorder(BorderFactory.createEmptyBorder());
        pane.getViewport().setBackground(CARD);
        pane.setOpaque(false);
        pane.getViewport().setOpaque(false);
        pane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        pane.getVerticalScrollBar().setUnitIncrement(18);
        return pane;
    }

    public static JTextArea area(String text, boolean mono) {
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(mono ? MONO : UI);
        area.setForeground(INK);
        area.setBackground(CARD);
        area.setBorder(BorderFactory.createEmptyBorder());
        return area;
    }

    public static void styleTable(JTable table) {
        table.setFont(UI);
        table.setForeground(INK);
        table.setBackground(Color.WHITE);
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xEFF3F9));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(INK);
        table.setAutoCreateRowSorter(false);
        table.setBorder(BorderFactory.createEmptyBorder());
        JTableHeader header = table.getTableHeader();
        header.setFont(SMALL_BOLD);
        header.setForeground(MUTED);
        header.setBackground(new Color(0xF7FAFE));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        header.setPreferredSize(new Dimension(10, 36));
        header.setReorderingAllowed(false);
        DefaultTableCellRenderer left = new DefaultTableCellRenderer();
        left.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        left.setHorizontalAlignment(JLabel.LEFT);
        table.setDefaultRenderer(Object.class, left);
        table.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
    }

    public static void tableHeaderPadding(JTable table, int leftPad) {
        JTableHeader header = table.getTableHeader();
        header.setDefaultRenderer(new HeaderRenderer(leftPad));
    }

    public static Color difficultyFg(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return SUCCESS;
            case MEDIUM:
                return WARN;
            default:
                return DANGER;
        }
    }

    public static Color difficultyBg(Difficulty difficulty) {
        switch (difficulty) {
            case EASY:
                return SUCCESS_SOFT;
            case MEDIUM:
                return WARN_SOFT;
            default:
                return DANGER_SOFT;
        }
    }

    public static Color scoreFg(double percent) {
        if (percent >= 80) {
            return SUCCESS;
        }
        if (percent >= 50) {
            return WARN;
        }
        return DANGER;
    }

    public static Color scoreBg(double percent) {
        if (percent >= 80) {
            return SUCCESS_SOFT;
        }
        if (percent >= 50) {
            return WARN_SOFT;
        }
        return DANGER_SOFT;
    }
    public static String prettyDate(String isoDate) {
        try {
            return LocalDate.parse(isoDate).format(PRETTY);
        } catch (RuntimeException ex) {
            return isoDate;
        }
    }

    public static String money(double amount) {
        return String.format(Locale.ENGLISH, "RM%.2f", amount);
    }

    public static String shortMoney(double amount) {
        return String.format(Locale.ENGLISH, "%.2f", amount);
    }

    public static void pad(JComponent component, int top, int left, int bottom, int right) {
        component.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }

    public static Insets insets(int top, int left, int bottom, int right) {
        return new Insets(top, left, bottom, right);
    }

    /**
     * Screen scaling factor (1.0 at 100%, 1.5 at 150%). HTML labels measure
     * their CSS pixel width in device pixels, so the width is divided by this
     * factor to keep wrapped text inside its card.
     */
    public static double uiScale() {
        try {
            return GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration()
                    .getDefaultTransform().getScaleX();
        } catch (RuntimeException ex) {
            return 1.0;
        }
    }

    /**
     * Wrapped HTML label text that fits the given logical width. Swing only
     * honours the {@code body width} attribute reliably (CSS widths are
     * measured differently), so the attribute is used here.
     */
    public static String html(String text, int logicalWidth) {
        int width = Math.max(logicalWidth - 18, 60);
        return "<html><body width='" + width + "'>" + escape(text) + "</body></html>";
    }

    public static String escape(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** Keeps a BoxLayout child at a readable height instead of stretching it. */
    public static void limitHeight(java.awt.Component component, int height) {
        if (component instanceof JComponent) {
            ((JComponent) component).setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, height));
        }
    }

    /** Keeps a BoxLayout child at its natural height. */
    public static void naturalHeight(java.awt.Component component) {
        if (component instanceof JComponent) {
            JComponent swing = (JComponent) component;
            int height = Math.max(swing.getPreferredSize().height, 8);
            swing.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        }
    }

    /** Header renderer that pads the first column like the cells below it. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;
        private final int leftPad;

        private HeaderRenderer(int leftPad) {
            this.leftPad = leftPad;
            setOpaque(true);
            setFont(SMALL_BOLD);
            setForeground(MUTED);
            setBackground(new Color(0xF7FAFE));
            setHorizontalAlignment(JLabel.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, LINE),
                    BorderFactory.createEmptyBorder(0, leftPad, 0, 8)));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            return this;
        }
    }

    static void clearViewport(JScrollPane pane) {
        JViewport viewport = pane.getViewport();
        viewport.setBackground(CARD);
    }
}
