package tutor.ui;

import tutor.ai.TutorReply;
import tutor.exception.LearningException;
import tutor.model.Student;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** Chat with the AI tutor: concept questions, question explanations and attempt reviews. */
public class TutorPanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;
    private final JPanel conversation = new JPanel();
    private final JTextField input = Theme.field(30);
    private final JScrollPane scroll;
    private final JLabel noteInfo = new JLabel();
    private boolean welcomeShown;

    public TutorPanel(AppShell shell) {
        this.shell = shell;
        setOpaque(false);
        setLayout(new BorderLayout(14, 0));

        JPanel chat = new JPanel(new BorderLayout(0, 10));
        chat.setOpaque(false);
        conversation.setOpaque(false);
        conversation.setLayout(new BoxLayout(conversation, BoxLayout.Y_AXIS));
        conversation.setBorder(BorderFactory.createEmptyBorder(4, 4, 8, 4));
        scroll = Theme.bareScroll(conversation);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        chat.add(scroll, BorderLayout.CENTER);
        chat.add(buildInputBar(), BorderLayout.SOUTH);
        add(chat, BorderLayout.CENTER);
        add(buildInfoCard(), BorderLayout.EAST);
    }

    private JComponent buildInputBar() {
        JPanel wrapper = new JPanel(new BorderLayout(8, 6));
        wrapper.setOpaque(false);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        chips.setOpaque(false);
        String[] examples = shell.facade().exampleQuestions();
        for (int i = 0; i < examples.length && i < 3; i++) {
            final String question = examples[i];
            FlatButton chip = new FlatButton(question, FlatButton.Kind.GHOST).compact();
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.addActionListener(e -> send(question));
            chips.add(chip);
        }
        wrapper.add(chips, BorderLayout.NORTH);

        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setOpaque(false);
        input.setPreferredSize(new Dimension(200, 40));
        input.addActionListener(e -> send(input.getText()));
        FlatButton ask = new FlatButton("Ask", FlatButton.Kind.PRIMARY);
        ask.setPreferredSize(new Dimension(88, 40));
        ask.addActionListener(e -> send(input.getText()));
        row.add(input, BorderLayout.CENTER);
        row.add(ask, BorderLayout.EAST);
        wrapper.add(row, BorderLayout.CENTER);
        return wrapper;
    }

    private JComponent buildInfoCard() {
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        card.setPreferredSize(new Dimension(320, 10));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("How the tutor explains");
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        title.setForeground(Theme.INK);
        content.add(title);
        content.add(Box.createVerticalStrut(10));

        String[] steps = {
            "1. Read the answer the student chose",
            "2. Quote the misconception for that option",
            "3. Show the correct answer with a reason",
            "4. Link the concept note for review"
        };
        for (int i = 0; i < steps.length; i++) {
            JLabel step = new JLabel(Theme.html(steps[i], 214));
            step.setFont(Theme.SMALL);
            step.setForeground(new Color(0x44576D));
            content.add(step);
            content.add(Box.createVerticalStrut(6));
        }
        content.add(Box.createVerticalStrut(10));

        noteInfo.setFont(Theme.SMALL_BOLD);
        noteInfo.setForeground(Theme.ACCENT_DARK);
        content.add(noteInfo);
        content.add(Box.createVerticalStrut(6));
        JLabel note = new JLabel(Theme.html("Concept notes live in notes.txt and are retrieved "
                + "with a keyword score, so the tutor works offline.", 214));
        note.setFont(Theme.SMALL);
        note.setForeground(Theme.MUTED);
        content.add(note);
        content.add(Box.createVerticalStrut(12));

        FlatButton explainLast = new FlatButton("Explain my last attempt",
                FlatButton.Kind.SOFT).compact();
        explainLast.addActionListener(e -> explainLastAttempt());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(explainLast);
        Theme.limitHeight(row, 38);
        content.add(row);
        content.add(Box.createVerticalGlue());

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private void explainLastAttempt() {
        try {
            Student student = shell.viewer();
            var attempts = shell.facade().attemptsFor(student.getMatricNo());
            if (attempts.length == 0) {
                shell.toast("Finish a quiz first, then I can review it.", false);
                return;
            }
            var last = attempts[attempts.length - 1];
            TutorReply reply = shell.facade().explainAttempt(student, last.getAttemptId());
            addBubble("Explain my attempt " + last.getAttemptId(), true, null);
            addBubble(reply.getText(), false, reply);
            shell.refreshScreen("progress");
            shell.toast("Attempt " + last.getAttemptId() + " reviewed by the tutor", true);
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    @Override
    public void refresh() {
        noteInfo.setText(shell.facade().notes().length + " concept notes  |  "
                + shell.facade().questions().length + " questions");
        if (!welcomeShown) {
            welcomeShown = true;
            addBubble("Hi " + firstName(shell.viewer().getFullName())
                    + "! Ask me why an answer is wrong, or type \"explain Q005\" to review a "
                    + "question from the bank.", false, null);
        }
    }

    public void askAbout(String questionId) {
        send("explain " + questionId);
    }

    public void send(String question) {
        String text = question == null ? "" : question.trim();
        if (text.isEmpty()) {
            shell.toast("Type a question first.", false);
            return;
        }
        input.setText("");
        addBubble(text, true, null);
        try {
            TutorReply reply = shell.facade().askTutor(shell.viewer(), text);
            addBubble(reply.getText(), false, reply);
            shell.toast("Tutor answered in Java: " + reply.getConfidencePercent()
                    + "% confidence, logged to activity.txt", true);
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    private void addBubble(String text, boolean fromUser, TutorReply reply) {
        JPanel row = new JPanel(new FlowLayout(fromUser ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        ChatBubble bubble = new ChatBubble(text, fromUser, reply);
        row.add(bubble);
        Theme.naturalHeight(row);
        conversation.add(row);
        conversation.revalidate();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JScrollBar bar = scroll.getVerticalScrollBar();
                bar.setValue(bar.getMaximum());
            }
        });
    }

    private static String firstName(String fullName) {
        int space = fullName.indexOf(' ');
        return space < 0 ? fullName : fullName.substring(0, space);
    }

    @Override
    public String title() {
        return "AI tutor";
    }

    @Override
    public String subtitle() {
        return "Explains wrong answers and retrieves the concept note to review";
    }

    /** One chat bubble with confidence and note metadata. */
    private static final class ChatBubble extends RoundedPanel {

        private static final long serialVersionUID = 1L;

        private ChatBubble(String text, boolean fromUser, TutorReply reply) {
            super(16, fromUser ? Theme.ACCENT : Color.WHITE,
                    fromUser ? null : new Color(0xE4EBF6));
            setLayout(new BorderLayout(0, 6));
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 14));

            JLabel body = new JLabel(Theme.html(text, 430));
            body.setFont(Theme.UI);
            body.setForeground(fromUser ? Color.WHITE : Theme.INK);
            add(body, BorderLayout.CENTER);

            if (reply != null) {
                JPanel meta = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
                meta.setOpaque(false);
                meta.add(new PillLabel(reply.getConfidencePercent() + "% confidence",
                        reply.isFallback() ? Theme.WARN : Theme.SUCCESS,
                        reply.isFallback() ? Theme.WARN_SOFT : Theme.SUCCESS_SOFT));
                if (reply.getNoteTitle() != null && !reply.getNoteTitle().isEmpty()) {
                    meta.add(new PillLabel("note: " + reply.getNoteTitle(), Theme.ACCENT_DARK,
                            Theme.ACCENT_SOFT));
                }
                add(meta, BorderLayout.SOUTH);
            }
        }
    }
}
