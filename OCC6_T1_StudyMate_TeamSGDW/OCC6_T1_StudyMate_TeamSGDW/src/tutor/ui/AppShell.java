package tutor.ui;

import tutor.exception.LearningException;
import tutor.model.Lecturer;
import tutor.model.Student;
import tutor.service.TutorFacade;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Application shell: sidebar navigation, page header, cards and status bar. */
public class AppShell extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final String[] KEYS = {
        "dashboard", "practice", "bank", "tutor", "progress", "data"
    };
    private static final String[] LABELS = {
        "Dashboard", "Practice", "Question bank", "AI tutor", "Progress", "Data files"
    };
    private static final Glyph.Kind[] ICONS = {
        Glyph.Kind.DASHBOARD, Glyph.Kind.REQUESTS, Glyph.Kind.SERVICES, Glyph.Kind.ASSISTANT,
        Glyph.Kind.REPORTS, Glyph.Kind.DATA
    };

    private final TutorFacade facade;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel titleLabel = new JLabel(" ");
    private final JLabel subtitleLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel("Ready");
    private final JLabel pathLabel = new JLabel();
    private final JLabel dateLabel = new JLabel();
    private final NavButton[] navButtons = new NavButton[KEYS.length];
    private final Screen[] screens = new Screen[KEYS.length];
    private final FlatButton studentToggle;
    private final FlatButton lecturerToggle;
    private final JLabel userName = new JLabel();
    private final JLabel userRole = new JLabel();
    private final Avatar avatar = new Avatar();

    private final Student viewer;
    private final Lecturer lecturerViewer;
    private boolean lecturerMode;
    private Timer toastTimer;

    public AppShell(TutorFacade facade) {
        this.facade = facade;
        this.viewer = facade.defaultStudent();
        this.lecturerViewer = facade.defaultLecturer();
        setLayout(new BorderLayout());
        setBackground(Theme.BG);

        studentToggle = new FlatButton("Student view", FlatButton.Kind.SOFT).compact();
        lecturerToggle = new FlatButton("Lecturer view", FlatButton.Kind.GHOST).compact();
        studentToggle.addActionListener(e -> setLecturerMode(false));
        lecturerToggle.addActionListener(e -> setLecturerMode(true));

        buildScreens();
        add(buildSidebar(), BorderLayout.WEST);
        add(buildBody(), BorderLayout.CENTER);
        refreshIdentity();
        setLecturerMode(false);
        showScreen("dashboard");
    }

    private void buildScreens() {
        screens[0] = new DashboardPanel(this);
        screens[1] = new PracticePanel(this);
        screens[2] = new BankPanel(this);
        screens[3] = new TutorPanel(this);
        screens[4] = new ProgressPanel(this);
        screens[5] = new DataFilesPanel(this);
    }

    // ------------------------------------------------------------------
    // layout
    // ------------------------------------------------------------------
    private JComponent buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.NAVY);
        sidebar.setPreferredSize(new Dimension(238, 900));
        sidebar.add(buildBrand(), BorderLayout.NORTH);

        JPanel nav = new JPanel();
        nav.setOpaque(false);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(BorderFactory.createEmptyBorder(6, 8, 10, 8));
        nav.add(sectionCaption("STUDY"));
        nav.add(Box.createVerticalStrut(8));
        for (int i = 0; i < KEYS.length; i++) {
            final String key = KEYS[i];
            NavButton button = new NavButton(LABELS[i], ICONS[i]);
            button.setMaximumSize(new Dimension(230, 44));
            button.setPreferredSize(new Dimension(230, 44));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(e -> showScreen(key));
            nav.add(button);
            nav.add(Box.createVerticalStrut(4));
            navButtons[i] = button;
        }
        sidebar.add(nav, BorderLayout.CENTER);
        sidebar.add(buildSidebarFooter(), BorderLayout.SOUTH);
        return sidebar;
    }

    private JComponent buildBrand() {
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(22, 20, 16, 18));

        JLabel mark = new JLabel("S") {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        mark.setPreferredSize(new Dimension(38, 38));
        mark.setForeground(Color.WHITE);
        mark.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mark.setHorizontalAlignment(JLabel.CENTER);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel name = new JLabel("StudyMate");
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel tag = new JLabel("Smart quiz and study tutor");
        tag.setForeground(new Color(0x8FA6BE));
        tag.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        text.add(name);
        text.add(Box.createVerticalStrut(2));
        text.add(tag);

        brand.add(mark, BorderLayout.WEST);
        brand.add(text, BorderLayout.CENTER);
        return brand;
    }

    private JComponent sectionCaption(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(0x5F7893));
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JComponent buildSidebarFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 14, 16, 14));

        RoundedPanel userCard = new RoundedPanel(14, Theme.NAVY_SOFT, null);
        userCard.setLayout(new BorderLayout(10, 0));
        userCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        userCard.add(avatar, BorderLayout.WEST);

        JPanel identity = new JPanel();
        identity.setOpaque(false);
        identity.setLayout(new BoxLayout(identity, BoxLayout.Y_AXIS));
        userName.setForeground(Color.WHITE);
        userName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userRole.setForeground(new Color(0x9DB2C9));
        userRole.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        identity.add(userName);
        identity.add(Box.createVerticalStrut(2));
        identity.add(userRole);
        userCard.add(identity, BorderLayout.CENTER);
        footer.add(userCard, BorderLayout.CENTER);
        return footer;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Theme.BG);
        body.add(buildHeader(), BorderLayout.NORTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Theme.BG);
        wrapper.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));
        for (int i = 0; i < KEYS.length; i++) {
            content.add((Component) screens[i], KEYS[i]);
        }
        content.setOpaque(false);
        wrapper.add(content, BorderLayout.CENTER);
        body.add(wrapper, BorderLayout.CENTER);
        body.add(buildStatusBar(), BorderLayout.SOUTH);
        return body;
    }

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(16, 24, 14, 24)));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titleLabel.setFont(Theme.H1);
        titleLabel.setForeground(Theme.INK);
        subtitleLabel.setFont(Theme.SMALL);
        subtitleLabel.setForeground(Theme.MUTED);
        titles.add(titleLabel);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitleLabel);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new java.awt.Insets(0, 0, 6, 0);
        JPanel toggles = new JPanel(new BorderLayout(6, 0));
        toggles.setOpaque(false);
        toggles.add(studentToggle, BorderLayout.WEST);
        toggles.add(lecturerToggle, BorderLayout.EAST);
        right.add(toggles, gbc);
        gbc.gridy = 1;
        gbc.insets = new java.awt.Insets(0, 0, 0, 0);
        dateLabel.setFont(Theme.SMALL);
        dateLabel.setForeground(Theme.MUTED);
        dateLabel.setHorizontalAlignment(JLabel.RIGHT);
        dateLabel.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy",
                Locale.ENGLISH)));
        right.add(dateLabel, gbc);

        header.add(titles, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(0xFAFCFF));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.LINE),
                BorderFactory.createEmptyBorder(7, 24, 7, 24)));
        statusLabel.setFont(Theme.SMALL);
        statusLabel.setForeground(Theme.MUTED);
        pathLabel.setFont(Theme.SMALL);
        pathLabel.setForeground(new Color(0x9AAABB));
        pathLabel.setText("Data folder: " + facade.getStore().getDataDir().toAbsolutePath()
                .normalize());
        bar.add(statusLabel, BorderLayout.WEST);
        bar.add(pathLabel, BorderLayout.EAST);
        return bar;
    }

    // ------------------------------------------------------------------
    // behaviour
    // ------------------------------------------------------------------
    public TutorFacade facade() {
        return facade;
    }

    public Student viewer() {
        return viewer;
    }

    public Lecturer lecturerViewer() {
        return lecturerViewer;
    }

    public boolean isLecturerMode() {
        return lecturerMode;
    }

    public void setLecturerMode(boolean lecturerMode) {
        this.lecturerMode = lecturerMode;
        studentToggle.setKind(lecturerMode ? FlatButton.Kind.GHOST : FlatButton.Kind.SOFT);
        lecturerToggle.setKind(lecturerMode ? FlatButton.Kind.SOFT : FlatButton.Kind.GHOST);
        refreshIdentity();
        refreshAll();
    }

    private void refreshIdentity() {
        if (lecturerMode) {
            userName.setText(lecturerViewer.getFullName());
            userRole.setText(lecturerViewer.getDepartment());
            avatar.setText(initials(lecturerViewer.getFullName()));
        } else {
            userName.setText(viewer.getFullName());
            userRole.setText(viewer.getMatricNo() + "  |  " + shorten(viewer.getProgramme(), 16));
            avatar.setText(initials(viewer.getFullName()));
        }
        avatar.repaint();
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private static String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.length && text.length() < 2; i++) {
            String part = parts[i];
            if (!part.isEmpty() && Character.isLetter(part.charAt(0))) {
                text.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return text.length() == 0 ? "?" : text.toString();
    }

    public void showScreen(String key) {
        int index = -1;
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) {
                index = i;
                break;
            }
        }
        if (index < 0) {
            return;
        }
        cards.show(content, key);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setSelected(i == index);
        }
        Screen screen = screens[index];
        screen.refresh();
        titleLabel.setText(screen.title());
        subtitleLabel.setText(screen.subtitle());
        revalidate();
        repaint();
    }

    public void refreshAll() {
        for (int i = 0; i < screens.length; i++) {
            screens[i].refresh();
        }
    }

    public void refreshScreen(String key) {
        for (int i = 0; i < KEYS.length; i++) {
            if (KEYS[i].equals(key)) {
                screens[i].refresh();
            }
        }
    }

    public Screen screenAt(int index) {
        return screens[index];
    }

    public void openQuestion(String questionId) {
        showScreen("bank");
        ((BankPanel) screens[2]).selectQuestion(questionId);
    }

    public void afterQuiz(String attemptId) {
        refreshAll();
        showScreen("progress");
        ((ProgressPanel) screens[4]).selectAttempt(attemptId);
    }

    public void clearStatus() {
        if (toastTimer != null) {
            toastTimer.stop();
        }
        statusLabel.setText("Ready");
        statusLabel.setForeground(Theme.MUTED);
    }

    public void toast(String message, boolean success) {
        statusLabel.setText(message);
        statusLabel.setForeground(success ? Theme.SUCCESS : Theme.DANGER);
        if (toastTimer != null) {
            toastTimer.stop();
        }
        toastTimer = new Timer(7000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                statusLabel.setText("Ready");
                statusLabel.setForeground(Theme.MUTED);
            }
        });
        toastTimer.setRepeats(false);
        toastTimer.start();
    }

    public void confirmReset() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Replace all saved data with the demo question bank?", "Reset demo data",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            facade.resetDemoData();
            refreshAll();
            showScreen("dashboard");
            toast("Demo data restored and saved to the data folder.", true);
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    /** Round avatar with the initials of the signed in user. */
    private static final class Avatar extends JComponent {

        private static final long serialVersionUID = 1L;
        private String text = "?";

        private Avatar() {
            setPreferredSize(new Dimension(36, 36));
        }

        private void setText(String text) {
            this.text = text;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0x2F6FED));
            g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            java.awt.FontMetrics metrics = g2.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(text)) / 2;
            int y = (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(text, x, y);
            g2.dispose();
        }
    }
}
