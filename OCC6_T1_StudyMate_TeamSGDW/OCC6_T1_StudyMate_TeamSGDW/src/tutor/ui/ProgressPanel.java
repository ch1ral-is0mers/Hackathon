package tutor.ui;

import tutor.ai.TutorReply;
import tutor.exception.LearningException;
import tutor.model.QuizAttempt;
import tutor.service.TopicMastery;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.nio.file.Files;
import java.nio.file.Path;

/** Attempt history, mastery summary and the exported study report. */
public class ProgressPanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
        "Attempt", "Topic", "Date", "Score", "Correct"
    };

    private final AppShell shell;
    private final ArrayTableModel model = new ArrayTableModel(COLUMNS);
    private final JTable table = new JTable(model);
    private final JPanel masteryBody = new JPanel();
    private final JLabel exportPath = new JLabel("Not exported yet");
    private final JLabel selectedLabel = new JLabel("Select an attempt to review");
    private final JLabel reviewText = new JLabel(" ");
    private QuizAttempt[] visible = new QuizAttempt[0];
    private String selectedId = "";

    public ProgressPanel(AppShell shell) {
        this.shell = shell;
        setOpaque(false);
        setLayout(new BorderLayout(14, 0));
        add(buildTableCard(), BorderLayout.CENTER);
        add(buildSideCard(), BorderLayout.EAST);
    }

    private JComponent buildTableCard() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 14, 18));

        JLabel title = new JLabel("Attempt history");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.INK);
        card.add(title, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.tableHeaderPadding(table, 10);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int[] widths = {86, 160, 100, 80, 180};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0 && row < visible.length) {
                selectedId = visible[row].getAttemptId();
                selectedLabel.setText(visible[row].getAttemptId() + "  |  "
                        + shell.facade().topicName(visible[row].getTopicId()));
                reviewText.setText(Theme.html("", 300));
            }
        });
        card.add(Theme.scroll(table), BorderLayout.CENTER);

        JLabel hint = new JLabel("The tutor can review every wrong answer of a selected attempt.");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        card.add(hint, BorderLayout.SOUTH);
        return card;
    }

    private JComponent buildSideCard() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(390, 10));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel summaryTitle = new JLabel("Study summary");
        summaryTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        summaryTitle.setForeground(Theme.INK);
        content.add(summaryTitle);
        content.add(Box.createVerticalStrut(6));
        FlatButton export = new FlatButton("Export study-summary.txt", FlatButton.Kind.PRIMARY);
        export.addActionListener(e -> exportSummary());
        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        exportRow.setOpaque(false);
        exportRow.add(export);
        Theme.limitHeight(exportRow, 44);
        content.add(exportRow);
        content.add(Box.createVerticalStrut(6));
        exportPath.setFont(new Font("Consolas", Font.PLAIN, 10));
        exportPath.setForeground(new Color(0x7A8CA0));
        content.add(exportPath);
        content.add(Box.createVerticalStrut(14));

        JLabel masteryTitle = new JLabel("Mastery by topic");
        masteryTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        masteryTitle.setForeground(Theme.INK);
        content.add(masteryTitle);
        content.add(Box.createVerticalStrut(8));
        masteryBody.setOpaque(false);
        masteryBody.setLayout(new BoxLayout(masteryBody, BoxLayout.Y_AXIS));
        content.add(masteryBody);
        content.add(Box.createVerticalStrut(14));

        selectedLabel.setFont(Theme.SMALL_BOLD);
        selectedLabel.setForeground(Theme.ACCENT_DARK);
        content.add(selectedLabel);
        content.add(Box.createVerticalStrut(4));
        reviewText.setFont(Theme.SMALL);
        reviewText.setForeground(new Color(0x44576D));
        content.add(reviewText);
        content.add(Box.createVerticalStrut(8));
        FlatButton explain = new FlatButton("Explain this attempt", FlatButton.Kind.SOFT);
        explain.addActionListener(e -> explainSelected());
        JPanel explainRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        explainRow.setOpaque(false);
        explainRow.add(explain);
        Theme.limitHeight(explainRow, 40);
        content.add(explainRow);
        content.add(Box.createVerticalGlue());

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void exportSummary() {
        try {
            Path path = shell.facade().exportSummary(shell.viewer());
            exportPath.setText(path.toAbsolutePath().normalize().toString());
            shell.toast("study-summary.txt written to the data folder", true);
            refresh();
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    private void explainSelected() {
        if (selectedId.isEmpty()) {
            shell.toast("Select an attempt in the table first.", false);
            return;
        }
        try {
            TutorReply reply = shell.facade().explainAttempt(shell.viewer(), selectedId);
            reviewText.setText(Theme.html(reply.getText(), 250));
            shell.toast("Attempt " + selectedId + " reviewed ("
                    + reply.getConfidencePercent() + "% confidence)", true);
            revalidate();
            repaint();
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    public void selectAttempt(String attemptId) {
        selectedId = attemptId == null ? "" : attemptId;
        refresh();
    }

    /** Demo driver: selects an attempt and asks the tutor to review it. */
    public void explainForDemo(String attemptId) {
        selectedId = attemptId;
        refresh();
        explainSelected();
    }

    @Override
    public void refresh() {
        QuizAttempt[] attempts = shell.facade().attemptsFor(shell.viewer().getMatricNo());
        QuizAttempt[] reversed = new QuizAttempt[attempts.length];
        for (int i = 0; i < attempts.length; i++) {
            reversed[i] = attempts[attempts.length - 1 - i];
        }
        visible = reversed;
        String[][] rows = new String[visible.length][COLUMNS.length];
        for (int i = 0; i < visible.length; i++) {
            QuizAttempt attempt = visible[i];
            rows[i][0] = attempt.getAttemptId();
            rows[i][1] = shell.facade().topicName(attempt.getTopicId());
            rows[i][2] = attempt.getDate() + " " + attempt.getTime();
            rows[i][3] = Math.round(attempt.getScorePercent()) + "%";
            rows[i][4] = attempt.getCorrect() + " / " + attempt.getTotal();
        }
        model.setRows(rows);

        int restore = -1;
        for (int i = 0; i < visible.length; i++) {
            if (visible[i].getAttemptId().equals(selectedId)) {
                restore = i;
                break;
            }
        }
        if (restore < 0 && visible.length > 0) {
            restore = 0;
            selectedId = visible[0].getAttemptId();
        }
        if (restore >= 0) {
            table.setRowSelectionInterval(restore, restore);
            selectedLabel.setText(selectedId + "  |  "
                    + shell.facade().topicName(visible[restore].getTopicId()));
        }

        masteryBody.removeAll();
        TopicMastery[] mastery = shell.facade().mastery(shell.viewer());
        for (int i = 0; i < mastery.length; i++) {
            TopicMastery row = mastery[i];
            JPanel block = new JPanel();
            block.setOpaque(false);
            block.setLayout(new BoxLayout(block, BoxLayout.Y_AXIS));
            block.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            JLabel name = new JLabel(row.getTopicName());
            name.setFont(Theme.SMALL);
            name.setForeground(Theme.INK);
            JLabel value = new JLabel(row.getAttempts() == 0 ? "-"
                    : Math.round(row.getPercent()) + "%");
            value.setFont(Theme.SMALL_BOLD);
            value.setForeground(row.getAttempts() == 0 ? Theme.MUTED
                    : Theme.scoreFg(row.getPercent()));
            top.add(name, BorderLayout.WEST);
            top.add(value, BorderLayout.EAST);
            MiniBar bar = new MiniBar(row.getPercent(), row.getAttempts() == 0);
            bar.setPreferredSize(new Dimension(10, 6));
            bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 6));
            block.add(top);
            block.add(Box.createVerticalStrut(4));
            block.add(bar);
            masteryBody.add(block);
        }
        masteryBody.revalidate();
        masteryBody.repaint();

        Path summary = shell.facade().getStore().getDataDir().resolve("study-summary.txt");
        if (Files.exists(summary)) {
            exportPath.setText(summary.toAbsolutePath().normalize().toString());
        }
        revalidate();
        repaint();
    }

    @Override
    public String title() {
        return "Progress";
    }

    @Override
    public String subtitle() {
        return "Attempt history, mastery per topic and the exported study summary";
    }

    /** Small accuracy bar. */
    private static final class MiniBar extends JComponent {

        private static final long serialVersionUID = 1L;
        private final double percent;
        private final boolean empty;

        private MiniBar(double percent, boolean empty) {
            this.percent = percent;
            this.empty = empty;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(0xEDF2F9));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            if (!empty) {
                int fill = (int) Math.round(getWidth() * Math.min(1.0, percent / 100.0));
                g2.setColor(Theme.scoreFg(percent));
                g2.fillRoundRect(0, 0, Math.max(4, fill), getHeight(), getHeight(), getHeight());
            }
            g2.dispose();
        }
    }
}
