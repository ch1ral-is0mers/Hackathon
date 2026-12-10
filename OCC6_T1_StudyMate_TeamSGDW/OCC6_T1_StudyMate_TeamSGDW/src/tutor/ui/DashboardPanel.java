package tutor.ui;

import tutor.model.QuizAttempt;
import tutor.model.Topic;
import tutor.service.DashboardStats;
import tutor.service.TopicMastery;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/** Student landing screen: KPI cards, topic mastery, recent attempts and next steps. */
public class DashboardPanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;
    private final JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
    private final JPanel masteryBody = new JPanel();
    private final JPanel attemptsBody = new JPanel();
    private final JPanel nextBody = new JPanel();
    private final JLabel streakLabel = new JLabel();

    public DashboardPanel(AppShell shell) {
        this.shell = shell;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));
        statsRow.setOpaque(false);
        add(statsRow, BorderLayout.NORTH);
        add(buildGrid(), BorderLayout.CENTER);
        for (JPanel body : new JPanel[] {masteryBody, attemptsBody, nextBody}) {
            body.setOpaque(false);
            body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        }
    }

    private JComponent buildGrid() {
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.58;
        gbc.weighty = 0.60;
        gbc.insets = new java.awt.Insets(0, 0, 14, 14);
        grid.add(card("Mastery by topic", "Correct answers per topic", masteryBody), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new java.awt.Insets(0, 0, 14, 0);
        grid.add(card("Recent attempts", "Newest first", attemptsBody), gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.58;
        gbc.weighty = 0.40;
        gbc.insets = new java.awt.Insets(0, 0, 0, 14);
        grid.add(card("What to do next", "A suggestion from your results", nextBody), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.42;
        gbc.insets = new java.awt.Insets(0, 0, 0, 0);
        grid.add(buildAskCard(), gbc);
        return grid;
    }

    private JComponent card(String title, String hint, JComponent body) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel name = new JLabel(title);
        name.setFont(new Font("Segoe UI", Font.BOLD, 14));
        name.setForeground(Theme.INK);
        JLabel note = new JLabel(hint);
        note.setFont(Theme.SMALL);
        note.setForeground(Theme.MUTED);
        header.add(name, BorderLayout.WEST);
        header.add(note, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JComponent buildAskCard() {
        RoundedPanel card = new RoundedPanel(16, Theme.NAVY, null);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Stuck on a question?");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);
        JLabel body = new JLabel(Theme.html("The AI tutor explains why an answer is wrong and "
                + "which concept to review.", 250));
        body.setFont(Theme.SMALL);
        body.setForeground(new Color(0xC7D6E6));
        text.add(title);
        text.add(Box.createVerticalStrut(6));
        text.add(body);
        text.add(Box.createVerticalStrut(14));
        FlatButton ask = new FlatButton("Open the AI tutor", FlatButton.Kind.PRIMARY);
        ask.addActionListener(e -> shell.showScreen("tutor"));
        JPanel row = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(ask);
        Theme.limitHeight(row, 44);
        text.add(row);
        card.add(text, BorderLayout.CENTER);

        streakLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        streakLabel.setForeground(new Color(0x8FA6BE));
        card.add(streakLabel, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refresh() {
        DashboardStats stats = shell.facade().stats(shell.viewer());

        statsRow.removeAll();
        statsRow.add(statCard("QUESTIONS ANSWERED", String.valueOf(stats.getQuestionsAnswered()),
                stats.getCorrectAnswers() + " correct", Theme.ACCENT));
        statsRow.add(statCard("ACCURACY", Math.round(stats.getAccuracy()) + "%",
                "across all attempts", Theme.scoreFg(stats.getAccuracy())));
        statsRow.add(statCard("ATTEMPTS", String.valueOf(stats.getAttempts()),
                "quizzes finished", Theme.SUCCESS));
        statsRow.add(statCard("NEEDS REVIEW", stats.getWeakestTopic(),
                "lowest topic accuracy", Theme.DANGER));

        fillMastery();
        fillAttempts();
        fillNext();
        streakLabel.setText(shell.facade().notes().length + " concept notes  |  "
                + stats.getBankSize() + " questions in the bank");
        revalidate();
        repaint();
    }

    private JComponent statCard(String caption, String value, String note, Color accent) {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 16));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        captionLabel.setForeground(Theme.MUTED);
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(truncateFont(value));
        valueLabel.setForeground(Theme.INK);
        JLabel noteLabel = new JLabel(note);
        noteLabel.setFont(Theme.SMALL);
        noteLabel.setForeground(accent);
        text.add(captionLabel);
        text.add(Box.createVerticalStrut(4));
        text.add(valueLabel);
        text.add(Box.createVerticalStrut(2));
        text.add(noteLabel);
        card.add(text, BorderLayout.CENTER);

        JComponent stripe = new JComponent() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillRoundRect(0, 4, 4, getHeight() - 8, 4, 4);
                g2.dispose();
            }
        };
        stripe.setPreferredSize(new Dimension(14, 10));
        card.add(stripe, BorderLayout.WEST);
        return card;
    }

    private Font truncateFont(String value) {
        return value.length() > 10 ? new Font("Segoe UI", Font.BOLD, 20) : Theme.STAT;
    }

    private void fillMastery() {
        masteryBody.removeAll();
        TopicMastery[] rows = shell.facade().mastery(shell.viewer());
        for (int i = 0; i < rows.length; i++) {
            TopicMastery row = rows[i];
            JPanel block = new JPanel();
            block.setOpaque(false);
            block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
            block.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel name = new JLabel(row.getTopicName());
            name.setFont(Theme.SMALL_BOLD);
            name.setForeground(Theme.INK);
            JLabel numbers = new JLabel(row.getAttempts() == 0 ? "not attempted"
                    : row.getCorrect() + " / " + row.getTotal() + "  ("
                            + Math.round(row.getPercent()) + "%)");
            numbers.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            numbers.setForeground(row.getAttempts() == 0 ? Theme.MUTED
                    : Theme.scoreFg(row.getPercent()));
            top.add(name, BorderLayout.WEST);
            top.add(numbers, BorderLayout.EAST);

            MasteryBar bar = new MasteryBar(row.getPercent(), row.getAttempts() == 0);
            bar.setPreferredSize(new Dimension(10, 8));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));

            block.add(top);
            block.add(Box.createVerticalStrut(6));
            block.add(bar);
            masteryBody.add(block);
        }
        masteryBody.add(Box.createVerticalGlue());
    }

    private void fillAttempts() {
        attemptsBody.removeAll();
        QuizAttempt[] attempts = shell.facade().recentAttempts(4);
        if (attempts.length == 0) {
            attemptsBody.add(empty("No attempts yet. Start with a short quiz."));
        }
        for (int i = 0; i < attempts.length; i++) {
            QuizAttempt attempt = attempts[i];
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xF0F4FA)),
                    BorderFactory.createEmptyBorder(8, 0, 8, 2)));
            PillLabel score = new PillLabel(Math.round(attempt.getScorePercent()) + "%",
                    Theme.scoreFg(attempt.getScorePercent()),
                    Theme.scoreBg(attempt.getScorePercent()));
            score.setPreferredSize(new Dimension(56, 24));
            score.setHorizontalAlignment(JLabel.CENTER);
            JPanel middle = new JPanel();
            middle.setOpaque(false);
            middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
            JLabel topic = new JLabel(shell.facade().topicName(attempt.getTopicId()));
            topic.setFont(Theme.SMALL_BOLD);
            topic.setForeground(Theme.INK);
            JLabel detail = new JLabel(attempt.getCorrect() + " of " + attempt.getTotal()
                    + "  |  " + attempt.getDate());
            detail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            detail.setForeground(Theme.MUTED);
            middle.add(topic);
            middle.add(Box.createVerticalStrut(2));
            middle.add(detail);
            row.add(score, BorderLayout.WEST);
            row.add(middle, BorderLayout.CENTER);
            Theme.limitHeight(row, 52);
            attemptsBody.add(row);
        }
        attemptsBody.add(Box.createVerticalGlue());
    }

    private void fillNext() {
        nextBody.removeAll();
        DashboardStats stats = shell.facade().stats(shell.viewer());
        String weakest = stats.getWeakestTopic();
        JLabel line = new JLabel(Theme.html(weakest.equals("-")
                ? "You have not finished a quiz yet. Start with Java Basics and let the tutor "
                        + "explain every wrong answer."
                : "Your lowest accuracy is in " + weakest + ". A short quiz there will show which "
                        + "concepts to review.", 460));
        line.setFont(Theme.UI);
        line.setForeground(new Color(0x44576D));
        nextBody.add(line);
        nextBody.add(Box.createVerticalStrut(12));

        JPanel actions = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        FlatButton practise = new FlatButton("Practise " + (weakest.equals("-") ? "Java Basics"
                : weakest), FlatButton.Kind.PRIMARY);
        practise.addActionListener(e -> {
            shell.showScreen("practice");
            ((PracticePanel) shell.screenAt(1)).presetTopic(
                    weakest.equals("-") ? "T01" : topicIdOf(weakest));
        });
        FlatButton bank = new FlatButton("Browse the question bank", FlatButton.Kind.GHOST);
        bank.addActionListener(e -> shell.showScreen("bank"));
        actions.add(practise);
        actions.add(bank);
        Theme.limitHeight(actions, 44);
        nextBody.add(actions);
        nextBody.add(Box.createVerticalGlue());
    }

    private String topicIdOf(String name) {
        Topic[] topics = shell.facade().topics();
        for (int i = 0; i < topics.length; i++) {
            if (topics[i].getName().equals(name)) {
                return topics[i].getTopicId();
            }
        }
        return "T01";
    }

    private JLabel empty(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        label.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        return label;
    }

    @Override
    public String title() {
        return "Dashboard";
    }

    @Override
    public String subtitle() {
        return shell.isLecturerMode()
                ? "Lecturer view - question bank and class accuracy"
                : "Student view - practise, review mistakes and track mastery";
    }

    /** Horizontal mastery bar coloured by accuracy. */
    private static final class MasteryBar extends JComponent {

        private static final long serialVersionUID = 1L;
        private final double percent;
        private final boolean empty;

        private MasteryBar(double percent, boolean empty) {
            this.percent = percent;
            this.empty = empty;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            g2.setColor(new Color(0xEDF2F9));
            g2.fillRoundRect(0, 0, width, height, height, height);
            if (!empty) {
                int fill = (int) Math.round(width * Math.min(1.0, percent / 100.0));
                g2.setColor(Theme.scoreFg(percent));
                g2.fillRoundRect(0, 0, Math.max(fill, 4), height, height, height);
            }
            g2.dispose();
        }
    }
}
