package tutor.ui;

import tutor.exception.LearningException;
import tutor.model.Difficulty;
import tutor.model.KnowledgeNote;
import tutor.model.MultipleChoiceQuestion;
import tutor.model.Question;
import tutor.model.Topic;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Lecturer dialog that adds one multiple-choice question to the bank. */
public class AddQuestionDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;
    private final JComboBox<String> topicBox;
    private final JComboBox<String> levelBox = Theme.combo(new String[] {"Easy", "Medium", "Hard"});
    private final JComboBox<String> correctBox = Theme.combo(new String[] {
        "A", "B", "C", "D"
    });
    private final JComboBox<String> noteBox;
    private final KnowledgeNote[] notes;
    private final JTextField prompt = Theme.field(30);
    private final JTextField[] options = new JTextField[4];
    private final JTextField explanation = Theme.field(30);
    private Question created;

    public AddQuestionDialog(AppShell shell) {
        super(SwingUtilities.getWindowAncestor(shell), "Add a question", ModalityType.APPLICATION_MODAL);
        this.shell = shell;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        Topic[] topics = shell.facade().topics();
        String[] topicNames = new String[topics.length];
        for (int i = 0; i < topics.length; i++) {
            topicNames[i] = topics[i].getName();
        }
        topicBox = Theme.combo(topicNames);
        notes = shell.facade().notes();
        String[] noteNames = new String[notes.length];
        for (int i = 0; i < notes.length; i++) {
            noteNames[i] = notes[i].getTitle();
        }
        noteBox = Theme.combo(noteNames);

        for (int i = 0; i < 4; i++) {
            options[i] = Theme.field(18);
        }

        setContentPane(buildContent());
        pack();
        setSize(660, getHeight());
        setResizable(false);
        setLocationRelativeTo(shell);
        validate();
    }

    private JComponent buildContent() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(Color.WHITE);
        root.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Add a multiple-choice question");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Theme.INK);
        JLabel subtitle = new JLabel(Theme.html("New questions are saved to questions.txt "
                + "immediately and appear in the bank and in quizzes.", 580));
        subtitle.setFont(Theme.SMALL);
        subtitle.setForeground(Theme.MUTED);
        header.add(title);
        header.add(Box.createVerticalStrut(4));
        header.add(subtitle);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(3, 0, 3, 10);

        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(label("Topic"), gbc);
        gbc.gridx = 1;
        topicBox.setPreferredSize(new Dimension(240, 34));
        form.add(topicBox, gbc);
        gbc.gridx = 2;
        form.add(label("Difficulty"), gbc);
        gbc.gridx = 3;
        levelBox.setPreferredSize(new Dimension(110, 34));
        form.add(levelBox, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(label("Question"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        prompt.setPreferredSize(new Dimension(470, 34));
        form.add(prompt, gbc);
        gbc.gridwidth = 1;

        for (int i = 0; i < 4; i++) {
            row++;
            gbc.gridx = 0;
            gbc.gridy = row;
            form.add(label("Option " + (char) ('A' + i)), gbc);
            gbc.gridx = 1;
            gbc.gridwidth = 3;
            form.add(options[i], gbc);
            gbc.gridwidth = 1;
        }

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(label("Correct"), gbc);
        gbc.gridx = 1;
        correctBox.setPreferredSize(new Dimension(80, 34));
        form.add(correctBox, gbc);
        gbc.gridx = 2;
        form.add(label("Concept note"), gbc);
        gbc.gridx = 3;
        noteBox.setPreferredSize(new Dimension(190, 34));
        form.add(noteBox, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(label("Explanation"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        explanation.setPreferredSize(new Dimension(470, 34));
        form.add(explanation, gbc);
        root.add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        FlatButton cancel = new FlatButton("Cancel", FlatButton.Kind.GHOST);
        cancel.addActionListener(e -> dispose());
        FlatButton create = new FlatButton("Add question", FlatButton.Kind.PRIMARY);
        create.addActionListener(e -> createQuestion());
        actions.add(cancel);
        actions.add(create);
        root.add(actions, BorderLayout.SOUTH);
        return root;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.SMALL);
        label.setForeground(Theme.MUTED);
        label.setPreferredSize(new Dimension(90, 30));
        return label;
    }

    private void createQuestion() {
        try {
            Topic[] topics = shell.facade().topics();
            Topic topic = topics[topicBox.getSelectedIndex()];
            Difficulty difficulty = Difficulty.fromIndex(levelBox.getSelectedIndex());
            KnowledgeNote note = notes[noteBox.getSelectedIndex()];
            String[] choices = new String[4];
            String[] misconceptions = new String[4];
            for (int i = 0; i < 4; i++) {
                choices[i] = options[i].getText();
                misconceptions[i] = "This option does not match the concept note \""
                        + note.getTitle() + "\".";
            }
            char correct = correctBox.getSelectedItem().toString().charAt(0);
            Question question = new MultipleChoiceQuestion(shell.facade().nextQuestionId(),
                    topic.getTopicId(), difficulty, prompt.getText(), note.getNoteId(),
                    explanation.getText(), choices, misconceptions, correct);
            shell.facade().addQuestion(shell.lecturerViewer(), question);
            created = question;
            dispose();
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        } catch (RuntimeException ex) {
            Dialogs.info(this, "Missing information", "Fill in the question, options and "
                    + "explanation before adding it.");
        }
    }

    public Question getCreated() {
        return created;
    }
}
