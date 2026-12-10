package tutor.ui;

import tutor.exception.LearningException;
import tutor.model.Difficulty;
import tutor.model.Question;
import tutor.model.QuizAttempt;
import tutor.model.Topic;
import tutor.service.AnswerResult;
import tutor.service.QuizSession;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

/** Quiz runner: setup, one question at a time, AI feedback and a summary. */
public class PracticePanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);

    private final JComboBox<String> topicBox;
    private final JComboBox<String> difficultyBox = Theme.combo(Difficulty.labels());
    private final JSpinner countSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 15, 1));
    private final JLabel availability = new JLabel(" ");
    private final JLabel setupHint = new JLabel(" ");

    private final JLabel progressLabel = new JLabel(" ");
    private final JLabel topicLabel = new JLabel(" ");
    private final JLabel promptLabel = new JLabel(" ");
    private final JPanel optionsPanel = new JPanel();
    private final JTextField shortAnswer = Theme.field(30);
    private final JPanel answerArea = new JPanel(new BorderLayout(0, 10));
    private final FlatButton submit = new FlatButton("Submit answer", FlatButton.Kind.PRIMARY);
    private final FlatButton next = new FlatButton("Next question", FlatButton.Kind.SOFT);
    private final RoundedPanel feedback = new RoundedPanel(14, new Color(0xF2F7FF), Theme.LINE);
    private final JLabel feedbackTitle = new JLabel(" ");
    private final JLabel feedbackText = new JLabel(" ");
    private final JPanel feedbackMeta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
    private final JProgressBarBar progressBar = new JProgressBarBar();

    private final JLabel summaryScore = new JLabel(" ");
    private final JLabel summaryText = new JLabel(" ");
    private final JPanel summaryList = new JPanel();
    private final FlatButton again = new FlatButton("Practise again", FlatButton.Kind.SOFT);
    private final FlatButton review = new FlatButton("Review questions", FlatButton.Kind.GHOST);

    private QuizSession session;
    private int index;
    private boolean answeredCurrent;
    private String selectedAnswer = "";
    private final ButtonGroup group = new ButtonGroup();

    public PracticePanel(AppShell shell) {
        this.shell = shell;
        Topic[] topics = shell.facade().topics();
        String[] names = new String[topics.length];
        for (int i = 0; i < topics.length; i++) {
            names[i] = topics[i].getName();
        }
        topicBox = Theme.combo(names);
        setOpaque(false);
        setLayout(new BorderLayout());
        body.setOpaque(false);
        body.add(buildSetup(), "setup");
        body.add(buildQuiz(), "quiz");
        body.add(buildSummary(), "summary");
        add(body, BorderLayout.CENTER);
        cards.show(body, "setup");
    }

    // ------------------------------------------------------------------
    // setup
    // ------------------------------------------------------------------
    private JComponent buildSetup() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel title = new JLabel("Build a practice quiz");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Theme.INK);
        JLabel subtitle = new JLabel(Theme.html("Choose a topic, a difficulty and how many "
                + "questions. Every wrong answer is explained by the AI tutor.", 560));
        subtitle.setFont(Theme.SMALL);
        subtitle.setForeground(Theme.MUTED);

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        card.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new java.awt.Insets(6, 0, 6, 14);

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(fieldLabel("Topic"), gbc);
        gbc.gridx = 1;
        topicBox.setPreferredSize(new Dimension(320, 38));
        form.add(topicBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        form.add(fieldLabel("Difficulty"), gbc);
        gbc.gridx = 1;
        difficultyBox.setPreferredSize(new Dimension(200, 38));
        form.add(difficultyBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        form.add(fieldLabel("Questions"), gbc);
        gbc.gridx = 1;
        countSpinner.setPreferredSize(new Dimension(110, 38));
        JPanel countRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        countRow.setOpaque(false);
        countRow.add(countSpinner);
        availability.setFont(Theme.SMALL);
        availability.setForeground(Theme.MUTED);
        countRow.add(availability);
        form.add(countRow, gbc);

        card.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        FlatButton start = new FlatButton("Start quiz", FlatButton.Kind.PRIMARY);
        start.addActionListener(e -> startQuiz());
        footer.add(start, BorderLayout.EAST);
        setupHint.setFont(Theme.SMALL);
        setupHint.setForeground(Theme.MUTED);
        footer.add(setupHint, BorderLayout.WEST);
        card.add(footer, BorderLayout.SOUTH);

        topicBox.addActionListener(e -> updateAvailability());
        difficultyBox.addActionListener(e -> updateAvailability());
        return card;
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        label.setPreferredSize(new Dimension(90, 38));
        return label;
    }

    private void updateAvailability() {
        Topic topic = selectedTopic();
        Difficulty difficulty = Difficulty.fromIndex(difficultyBox.getSelectedIndex());
        int available = topic == null ? 0
                : shell.facade().questionsFor(topic.getTopicId(), difficulty).length;
        availability.setText(available + " question(s) available");
        setupHint.setText(shell.isLecturerMode()
                ? "Lecturer view: switch to Student view to take a quiz."
                : "Tip: start with 5 questions to warm up.");
    }

    private Topic selectedTopic() {
        Topic[] topics = shell.facade().topics();
        int index = topicBox.getSelectedIndex();
        return index < 0 || index >= topics.length ? null : topics[index];
    }

    private void startQuiz() {
        if (shell.isLecturerMode()) {
            Dialogs.info(this, "Student action",
                    "Quizzes are taken by students. Switch to Student view to practise.");
            return;
        }
        Topic topic = selectedTopic();
        if (topic == null) {
            shell.toast("Choose a topic first.", false);
            return;
        }
        try {
            session = shell.facade().startQuiz(shell.viewer(), topic.getTopicId(),
                    (Integer) countSpinner.getValue(),
                    Difficulty.fromIndex(difficultyBox.getSelectedIndex()));
            index = 0;
            cards.show(body, "quiz");
            renderQuestion();
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    // ------------------------------------------------------------------
    // quiz
    // ------------------------------------------------------------------
    private JComponent buildQuiz() {
        JPanel column = new JPanel(new BorderLayout(0, 12));
        column.setOpaque(false);

        RoundedPanel top = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        top.setLayout(new BorderLayout(0, 10));
        top.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        progressLabel.setFont(Theme.SMALL_BOLD);
        progressLabel.setForeground(Theme.MUTED);
        topicLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        topicLabel.setForeground(Theme.INK);
        row.add(progressLabel, BorderLayout.WEST);
        row.add(topicLabel, BorderLayout.EAST);
        top.add(row, BorderLayout.NORTH);
        top.add(progressBar, BorderLayout.CENTER);
        column.add(top, BorderLayout.NORTH);

        RoundedPanel questionCard = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        questionCard.setLayout(new BorderLayout(0, 14));
        questionCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        promptLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        promptLabel.setForeground(Theme.INK);
        questionCard.add(promptLabel, BorderLayout.NORTH);

        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        shortAnswer.setPreferredSize(new Dimension(300, 40));
        answerArea.setOpaque(false);
        answerArea.add(optionsPanel, BorderLayout.CENTER);
        questionCard.add(answerArea, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        actions.add(submit);
        actions.add(next);
        next.setVisible(false);
        submit.addActionListener(e -> submitAnswer());
        next.addActionListener(e -> advance());
        questionCard.add(actions, BorderLayout.SOUTH);
        Theme.naturalHeight(questionCard);
        JPanel stack = new JPanel(new BorderLayout(0, 10));
        stack.setOpaque(false);
        stack.add(questionCard, BorderLayout.NORTH);
        column.add(stack, BorderLayout.CENTER);

        feedback.setLayout(new BorderLayout(0, 6));
        feedback.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        feedback.setVisible(false);
        feedbackTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        feedbackText.setFont(Theme.SMALL);
        feedbackText.setForeground(new Color(0x44576D));
        feedbackTitle.setAlignmentX(LEFT_ALIGNMENT);
        feedbackText.setAlignmentX(LEFT_ALIGNMENT);
        feedbackMeta.setOpaque(false);
        feedbackMeta.setAlignmentX(LEFT_ALIGNMENT);
        JPanel feedbackTextWrap = new JPanel();
        feedbackTextWrap.setOpaque(false);
        feedbackTextWrap.setLayout(new BoxLayout(feedbackTextWrap, BoxLayout.Y_AXIS));
        feedbackTextWrap.setAlignmentX(LEFT_ALIGNMENT);
        feedbackTextWrap.add(feedbackText);
        feedbackTextWrap.add(Box.createVerticalStrut(6));
        feedbackTextWrap.add(feedbackMeta);
        feedback.add(feedbackTitle, BorderLayout.NORTH);
        feedback.add(feedbackTextWrap, BorderLayout.CENTER);
        feedback.setAlignmentX(LEFT_ALIGNMENT);
        JPanel feedbackWrap = new JPanel(new BorderLayout());
        feedbackWrap.setOpaque(false);
        feedbackWrap.add(feedback, BorderLayout.NORTH);
        stack.add(feedbackWrap, BorderLayout.CENTER);
        return column;
    }

    private void renderQuestion() {
        if (session == null) {
            return;
        }
        Question question = session.getQuestions()[index];
        answeredCurrent = false;
        selectedAnswer = "";
        progressLabel.setText("Question " + (index + 1) + " of " + session.size());
        topicLabel.setText(session.getTopic().getName() + "  |  "
                + session.getDifficultyLabel());
        promptLabel.setText(Theme.html(question.getPrompt(), 620));
        progressBar.setProgress((index + 1) / (double) session.size());

        optionsPanel.removeAll();
        answerArea.removeAll();
        group.clearSelection();
        if (question.choices().length == 0) {
            answerArea.add(shortAnswer, BorderLayout.CENTER);
            shortAnswer.setText("");
            shortAnswer.setEnabled(true);
            shortAnswer.requestFocusInWindow();
        } else {
            optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
            String[] choices = question.choices();
            for (int i = 0; i < choices.length; i++) {
                String label = question.typeCode().equals("MCQ")
                        ? (char) ('A' + i) + ". " + choices[i] : choices[i];
                JRadioButton option = new JRadioButton(label);
                option.setOpaque(false);
                option.setFont(Theme.UI);
                option.setForeground(Theme.INK);
                option.setActionCommand(question.typeCode().equals("MCQ")
                        ? String.valueOf((char) ('A' + i)) : choices[i]);
                option.setBorder(new EmptyBorder(6, 2, 6, 2));
                option.setFocusPainted(false);
                group.add(option);
                option.addActionListener(e -> selectedAnswer = option.getActionCommand());
                optionsPanel.add(option);
            }
            answerArea.add(optionsPanel, BorderLayout.CENTER);
        }
        feedback.setVisible(false);
        submit.setEnabled(true);
        next.setVisible(false);
        answerArea.revalidate();
        answerArea.repaint();
        revalidate();
        repaint();
    }

    private void submitAnswer() {
        if (session == null || answeredCurrent) {
            return;
        }
        String given = selectedAnswer;
        Question question = session.getQuestions()[index];
        if (question.choices().length == 0) {
            given = shortAnswer.getText();
        } else if (given == null || given.isEmpty()) {
            shell.toast("Choose an option before submitting.", false);
            return;
        }
        try {
            AnswerResult result = shell.facade().answer(session, question.getQuestionId(), given);
            answeredCurrent = true;
            submit.setEnabled(false);
            if (question.choices().length == 0) {
                shortAnswer.setEnabled(false);
            }
            showFeedback(result);
            next.setText(index == session.size() - 1 ? "Finish quiz" : "Next question");
            next.setVisible(true);
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    private void showFeedback(AnswerResult result) {
        feedback.setVisible(true);
        feedback.setFillColor(result.isCorrect() ? Theme.SUCCESS_SOFT : Theme.WARN_SOFT);
        feedback.setBorderColor(Theme.LINE);
        feedbackTitle.setText(result.isCorrect() ? "Correct" : "Not quite - here is why");
        feedbackTitle.setForeground(result.isCorrect() ? Theme.SUCCESS : Theme.WARN);
        feedbackText.setText(Theme.html(result.getReply().getText(), 620));
        feedbackMeta.removeAll();
        feedbackMeta.add(new PillLabel(result.getReply().getConfidencePercent() + "% confidence",
                result.isCorrect() ? Theme.SUCCESS : Theme.ACCENT_DARK,
                result.isCorrect() ? Theme.SUCCESS_SOFT : Theme.ACCENT_SOFT));
        if (result.getReply().getNoteTitle() != null
                && !result.getReply().getNoteTitle().isEmpty()) {
            feedbackMeta.add(new PillLabel("note: " + result.getReply().getNoteTitle(),
                    Theme.MUTED, Theme.CHIP));
        }
        feedback.revalidate();
        feedback.repaint();
    }

    private void advance() {
        if (!answeredCurrent) {
            return;
        }
        if (index == session.size() - 1) {
            finishQuiz();
            return;
        }
        index++;
        renderQuestion();
    }

    private void finishQuiz() {
        try {
            QuizAttempt attempt = shell.facade().finish(session);
            showSummary(attempt);
            shell.refreshScreen("dashboard");
            shell.toast(attempt.getAttemptId() + " saved to attempts.txt ("
                    + attempt.getCorrect() + "/" + attempt.getTotal() + ")", true);
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    // ------------------------------------------------------------------
    // summary
    // ------------------------------------------------------------------
    private JComponent buildSummary() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));
        summaryScore.setFont(new Font("Segoe UI", Font.BOLD, 34));
        summaryScore.setForeground(Theme.INK);
        summaryText.setFont(Theme.UI);
        summaryText.setForeground(Theme.MUTED);
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(summaryScore);
        header.add(Box.createVerticalStrut(4));
        header.add(summaryText);
        card.add(header, BorderLayout.NORTH);

        summaryList.setOpaque(false);
        summaryList.setLayout(new BoxLayout(summaryList, BoxLayout.Y_AXIS));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actions.setOpaque(false);
        actions.add(again);
        actions.add(review);
        again.addActionListener(e -> {
            cards.show(body, "setup");
            updateAvailability();
        });
        review.addActionListener(e -> shell.showScreen("bank"));

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.add(summaryList);
        stack.add(Box.createVerticalStrut(16));
        stack.add(actions);
        stack.add(Box.createVerticalGlue());
        card.add(stack, BorderLayout.CENTER);
        return card;
    }

    private void showSummary(QuizAttempt attempt) {
        summaryScore.setText(attempt.getCorrect() + " / " + attempt.getTotal() + "  ("
                + Math.round(attempt.getScorePercent()) + "%)");
        summaryScore.setForeground(Theme.scoreFg(attempt.getScorePercent()));
        summaryText.setText("Attempt " + attempt.getAttemptId() + " saved. Every wrong answer was "
                + "explained by the tutor; ask for a full review in Progress.");
        summaryList.removeAll();
        Question[] questions = session.getQuestions();
        for (int i = 0; i < questions.length; i++) {
            Question question = questions[i];
            String given = session.answerFor(i);
            boolean correct = question.isCorrect(given);
            JPanel row = new JPanel(new BorderLayout(8, 0));
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
            JLabel mark = new JLabel(correct ? "Correct" : "Wrong");
            mark.setFont(Theme.SMALL_BOLD);
            mark.setForeground(correct ? Theme.SUCCESS : Theme.DANGER);
            mark.setPreferredSize(new Dimension(64, 18));
            JLabel text = new JLabel(question.getQuestionId() + "  " + question.shortPrompt(90));
            text.setFont(Theme.SMALL);
            text.setForeground(new Color(0x44576D));
            row.add(mark, BorderLayout.WEST);
            row.add(text, BorderLayout.CENTER);
            Theme.limitHeight(row, 32);
            summaryList.add(row);
        }
        summaryList.revalidate();
        summaryList.repaint();
        cards.show(body, "summary");
    }

    /** Called by the dashboard to jump into a topic. */
    public void presetTopic(String topicId) {
        cards.show(body, "setup");
        Topic[] topics = shell.facade().topics();
        for (int i = 0; i < topics.length; i++) {
            if (topics[i].getTopicId().equalsIgnoreCase(topicId)) {
                topicBox.setSelectedIndex(i);
                break;
            }
        }
        updateAvailability();
    }

    /** Demo driver: starts a quiz for the screenshot tool. */
    public void startForDemo(String topicId, int count) {
        Topic[] topics = shell.facade().topics();
        for (int i = 0; i < topics.length; i++) {
            if (topics[i].getTopicId().equalsIgnoreCase(topicId)) {
                topicBox.setSelectedIndex(i);
                break;
            }
        }
        countSpinner.setValue(count);
        startQuiz();
    }

    /** Demo driver: selects an option (or types a short answer) and submits it. */
    public void answerForDemo(String answer) {
        if (session == null) {
            return;
        }
        Question question = session.getQuestions()[index];
        selectedAnswer = answer;
        if (question.choices().length == 0) {
            shortAnswer.setText(answer);
        } else {
            java.awt.Component[] components = optionsPanel.getComponents();
            for (int i = 0; i < components.length; i++) {
                if (components[i] instanceof JRadioButton) {
                    JRadioButton radio = (JRadioButton) components[i];
                    if (radio.getActionCommand().equals(answer)) {
                        radio.setSelected(true);
                    }
                }
            }
        }
        submitAnswer();
    }

    /** Demo driver: answers the rest of the quiz and finishes it. */
    public void completeForDemo() {
        int guard = 0;
        while (session != null && !session.isClosed() && guard < 30) {
            guard++;
            if (!answeredCurrent) {
                answerForDemo("A");
            }
            if (index == session.size() - 1) {
                advance();
                return;
            }
            advance();
        }
    }

    @Override
    public void refresh() {
        updateAvailability();
    }

    @Override
    public String title() {
        return "Practice";
    }

    @Override
    public String subtitle() {
        return "Answer questions and get an explanation for every mistake";
    }

    /** Thin progress bar painted by hand. */
    private static final class JProgressBarBar extends JComponent {

        private static final long serialVersionUID = 1L;
        private double progress;

        private void setProgress(double progress) {
            this.progress = progress;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int height = getHeight();
            g2.setColor(new Color(0xEDF2F9));
            g2.fillRoundRect(0, 0, getWidth(), height, height, height);
            g2.setColor(Theme.ACCENT);
            g2.fillRoundRect(0, 0, Math.max(4, (int) (getWidth() * progress)), height, height,
                    height);
            g2.dispose();
        }
    }
}
