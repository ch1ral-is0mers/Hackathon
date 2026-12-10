package tutor.ui;

import tutor.model.Difficulty;
import tutor.model.KnowledgeNote;
import tutor.model.Question;
import tutor.model.Topic;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/** Browsable question bank with a detail card and a lecturer "add" action. */
public class BankPanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
        "ID", "Topic", "Type", "Level", "Question", "Answer"
    };

    private final AppShell shell;
    private final ArrayTableModel model = new ArrayTableModel(COLUMNS);
    private final JTable table = new JTable(model);
    private final JTextField search = Theme.field(18);
    private final JComboBox<String> topicBox;
    private final JComboBox<String> levelBox = Theme.combo(Difficulty.labels());
    private final JPanel detailBody = new JPanel();
    private final JLabel countLabel = new JLabel(" ");
    private final FlatButton addButton = new FlatButton("+  Add question", FlatButton.Kind.PRIMARY);

    private Question[] visible = new Question[0];
    private String selectedId = "";

    public BankPanel(AppShell shell) {
        this.shell = shell;
        Topic[] topics = shell.facade().topics();
        String[] names = new String[topics.length + 1];
        names[0] = "All topics";
        for (int i = 0; i < topics.length; i++) {
            names[i + 1] = topics[i].getName();
        }
        topicBox = Theme.combo(names);

        setOpaque(false);
        setLayout(new BorderLayout(14, 0));
        add(buildList(), BorderLayout.CENTER);
        add(buildDetail(), BorderLayout.EAST);
        wire();
    }

    private JComponent buildList() {
        JPanel column = new JPanel(new BorderLayout(0, 10));
        column.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(8, 0));
        toolbar.setOpaque(false);
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel(new Glyph(Glyph.Kind.SEARCH, 16, Theme.MUTED)));
        left.add(search);
        left.add(topicBox);
        left.add(levelBox);
        toolbar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        countLabel.setFont(Theme.SMALL);
        countLabel.setForeground(Theme.MUTED);
        addButton.addActionListener(e -> openAddDialog());
        right.add(countLabel);
        right.add(addButton);
        toolbar.add(right, BorderLayout.EAST);
        column.add(toolbar, BorderLayout.NORTH);

        Theme.styleTable(table);
        Theme.tableHeaderPadding(table, 10);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        int[] widths = {52, 116, 96, 62, 300, 190};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0 && row < visible.length) {
                selectedId = visible[row].getQuestionId();
                showDetail(visible[row]);
            }
        });

        JScrollPane scroll = Theme.scroll(table);
        column.add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("Every question stores the correct answer, an explanation and "
                + "the concept note the tutor quotes.");
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        column.add(hint, BorderLayout.SOUTH);
        return column;
    }

    private JComponent buildDetail() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        card.setPreferredSize(new Dimension(366, 10));
        JLabel heading = new JLabel("Question details");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 14));
        heading.setForeground(Theme.INK);
        card.add(heading, BorderLayout.NORTH);
        detailBody.setOpaque(false);
        detailBody.setLayout(new BoxLayout(detailBody, BoxLayout.Y_AXIS));
        card.add(detailBody, BorderLayout.CENTER);
        return card;
    }

    private void wire() {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                reload();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                reload();
            }
        };
        search.getDocument().addDocumentListener(listener);
        topicBox.addActionListener(e -> reload());
        levelBox.addActionListener(e -> reload());
    }

    @Override
    public void refresh() {
        addButton.setVisible(shell.isLecturerMode());
        reload();
    }

    private void reload() {
        String needle = search.getText().trim().toLowerCase();
        int topicIndex = topicBox.getSelectedIndex();
        Difficulty difficulty = Difficulty.fromIndex(levelBox.getSelectedIndex());
        Question[] all = shell.facade().questions();
        Question[] hits = new Question[all.length];
        int found = 0;
        for (int i = 0; i < all.length; i++) {
            Question question = all[i];
            if (topicIndex > 0) {
                Topic topic = shell.facade().topics()[topicIndex - 1];
                if (!question.getTopicId().equals(topic.getTopicId())) {
                    continue;
                }
            }
            if (difficulty != null && question.getDifficulty() != difficulty) {
                continue;
            }
            String haystack = (question.getQuestionId() + " " + question.getPrompt() + " "
                    + question.correctAnswerText() + " " + question.getExplanation()).toLowerCase();
            if (!needle.isEmpty() && !haystack.contains(needle)) {
                continue;
            }
            hits[found] = question;
            found++;
        }
        visible = new Question[found];
        for (int i = 0; i < found; i++) {
            visible[i] = hits[i];
        }

        String[][] rows = new String[visible.length][COLUMNS.length];
        for (int i = 0; i < visible.length; i++) {
            Question question = visible[i];
            rows[i][0] = question.getQuestionId();
            rows[i][1] = shell.facade().topicName(question.getTopicId());
            rows[i][2] = question.typeLabel();
            rows[i][3] = question.getDifficulty().label();
            rows[i][4] = question.shortPrompt(70);
            rows[i][5] = question.correctAnswerText();
        }
        model.setRows(rows);
        countLabel.setText(visible.length + " of " + all.length + " questions");

        int restore = -1;
        for (int i = 0; i < visible.length; i++) {
            if (visible[i].getQuestionId().equals(selectedId)) {
                restore = i;
                break;
            }
        }
        if (restore < 0 && visible.length > 0) {
            restore = 0;
        }
        if (restore >= 0) {
            table.setRowSelectionInterval(restore, restore);
            selectedId = visible[restore].getQuestionId();
            showDetail(visible[restore]);
        } else {
            detailBody.removeAll();
            detailBody.add(new JLabel("No question matches the filters."));
            detailBody.revalidate();
            detailBody.repaint();
        }
    }

    public void selectQuestion(String questionId) {
        selectedId = questionId == null ? "" : questionId;
        reload();
    }

    private void showDetail(Question question) {
        detailBody.removeAll();
        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        JLabel id = new JLabel(question.getQuestionId());
        id.setFont(new Font("Segoe UI", Font.BOLD, 20));
        id.setForeground(Theme.INK);
        PillLabel level = new PillLabel(question.getDifficulty().label(),
                Theme.difficultyFg(question.getDifficulty()),
                Theme.difficultyBg(question.getDifficulty()));
        level.setHorizontalAlignment(JLabel.CENTER);
        level.setPreferredSize(new Dimension(74, 24));
        JPanel levelWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        levelWrap.setOpaque(false);
        levelWrap.add(level);
        titleRow.add(id, BorderLayout.WEST);
        titleRow.add(levelWrap, BorderLayout.EAST);
        Theme.limitHeight(titleRow, 30);
        detailBody.add(titleRow);

        JLabel type = new JLabel(question.typeLabel() + "  |  "
                + shell.facade().topicName(question.getTopicId()));
        type.setFont(Theme.SMALL);
        type.setForeground(Theme.MUTED);
        detailBody.add(type);
        detailBody.add(Box.createVerticalStrut(10));

        JLabel prompt = new JLabel(Theme.html(question.getPrompt(), 300));
        prompt.setFont(Theme.UI);
        prompt.setForeground(new Color(0x33475B));
        JPanel promptRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        promptRow.setOpaque(false);
        promptRow.add(prompt);
        detailBody.add(promptRow);
        detailBody.add(Box.createVerticalStrut(10));

        if (question.choices().length > 0) {
            String[] choices = question.choices();
            for (int i = 0; i < choices.length; i++) {
                boolean correct = question.correctAnswerText().startsWith(
                        question.typeCode().equals("MCQ") ? String.valueOf((char) ('A' + i)) : "");
                String prefix = question.typeCode().equals("MCQ")
                        ? (char) ('A' + i) + ". " : "";
                JLabel option = new JLabel(Theme.html(prefix + choices[i], 280));
                option.setFont(Theme.SMALL);
                option.setForeground(correct ? Theme.SUCCESS : new Color(0x44576D));
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                row.setOpaque(false);
                row.add(option);
                detailBody.add(row);
                detailBody.add(Box.createVerticalStrut(3));
            }
            detailBody.add(Box.createVerticalStrut(6));
        }

        detailBody.add(keyValue("Correct answer", question.correctAnswerText()));
        detailBody.add(Box.createVerticalStrut(4));
        detailBody.add(keyValue("Explanation", question.getExplanation()));

        KnowledgeNote note = shell.facade().findNote(question.getConceptId());
        if (note != null) {
            detailBody.add(Box.createVerticalStrut(4));
            JLabel noteLabel = new JLabel(Theme.html("Concept note: " + note.getTitle() + " - "
                    + note.getBody(), 290));
            noteLabel.setFont(Theme.SMALL);
            noteLabel.setForeground(Theme.MUTED);
            JPanel noteRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            noteRow.setOpaque(false);
            noteRow.add(noteLabel);
            detailBody.add(noteRow);
        }

        detailBody.add(Box.createVerticalStrut(12));
        FlatButton ask = new FlatButton("Explain with the tutor", FlatButton.Kind.SOFT);
        ask.addActionListener(e -> {
            shell.showScreen("tutor");
            ((TutorPanel) shell.screenAt(3)).askAbout(question.getQuestionId());
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(ask);
        Theme.limitHeight(actions, 40);
        detailBody.add(actions);
        detailBody.add(Box.createVerticalGlue());
        detailBody.revalidate();
        detailBody.repaint();
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    private JComponent keyValue(String key, String value) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setOpaque(false);
        JLabel keyLabel = new JLabel(key);
        keyLabel.setFont(Theme.SMALL);
        keyLabel.setForeground(Theme.MUTED);
        keyLabel.setPreferredSize(new Dimension(88, 16));
        JLabel valueLabel = new JLabel(Theme.html(value, 260));
        valueLabel.setFont(Theme.SMALL_BOLD);
        valueLabel.setForeground(new Color(0x33475B));
        row.add(keyLabel, BorderLayout.WEST);
        row.add(valueLabel, BorderLayout.CENTER);
        Theme.naturalHeight(row);
        return row;
    }

    private void openAddDialog() {
        if (!shell.isLecturerMode()) {
            Dialogs.info(this, "Lecturer action",
                    "Switch to Lecturer view to add questions.");
            return;
        }
        AddQuestionDialog dialog = new AddQuestionDialog(shell);
        dialog.setVisible(true);
        if (dialog.getCreated() != null) {
            shell.refreshAll();
            shell.toast("Question " + dialog.getCreated().getQuestionId()
                    + " saved to questions.txt", true);
            selectQuestion(dialog.getCreated().getQuestionId());
        }
    }

    @Override
    public String title() {
        return "Question bank";
    }

    @Override
    public String subtitle() {
        return "Browse every question with its answer, explanation and concept note";
    }
}
