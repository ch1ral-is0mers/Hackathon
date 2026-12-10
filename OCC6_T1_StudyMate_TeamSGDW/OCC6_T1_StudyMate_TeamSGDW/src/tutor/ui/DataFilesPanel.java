package tutor.ui;

import tutor.exception.LearningException;
import tutor.exception.DataFileException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.nio.file.Path;

/**
 * Shows the plain text tables the backend saves, so the file I/O requirement
 * can be demonstrated live: edit a request, watch the .txt line change.
 */
public class DataFilesPanel extends JPanel implements Screen {

    private static final long serialVersionUID = 1L;

    private final AppShell shell;
    private final FlatButton[] fileButtons;
    private final String[] fileNames;
    private final JTextArea preview = Theme.area("", true);
    private final JLabel fileTitle = new JLabel(" ");
    private final JLabel fileMeta = new JLabel(" ");
    private String selected = "questions.txt";

    public DataFilesPanel(AppShell shell) {
        this.shell = shell;
        this.fileNames = shell.facade().getStore().getFileNames();
        this.fileButtons = new FlatButton[fileNames.length];
        setOpaque(false);
        setLayout(new BorderLayout(0, 12));
        add(buildToolbar(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setOpaque(false);
        JLabel path = new JLabel("Saved under " + shell.facade().getStore().getDataDir()
                .toAbsolutePath().normalize());
        path.setFont(Theme.SMALL);
        path.setForeground(Theme.MUTED);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        FlatButton save = new FlatButton("Save all tables", FlatButton.Kind.GHOST).compact();
        save.addActionListener(e -> saveNow());
        FlatButton reset = new FlatButton("Reset demo data", FlatButton.Kind.GHOST).compact();
        reset.addActionListener(e -> shell.confirmReset());
        actions.add(save);
        actions.add(reset);

        bar.add(path, BorderLayout.WEST);
        bar.add(actions, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(14, 0));
        body.setOpaque(false);

        RoundedPanel listCard = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        listCard.setLayout(new BorderLayout(0, 8));
        listCard.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        listCard.setPreferredSize(new Dimension(272, 10));
        JLabel listTitle = new JLabel("Text tables");
        listTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        listTitle.setForeground(Theme.INK);
        listCard.add(listTitle, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        for (int i = 0; i < fileNames.length; i++) {
            final String name = fileNames[i];
            FlatButton button = new FlatButton(name, FlatButton.Kind.GHOST).compact();
            button.setHorizontalAlignment(FlatButton.LEFT);
            button.setMaximumSize(new Dimension(240, 34));
            button.setPreferredSize(new Dimension(240, 34));
            button.setAlignmentX(LEFT_ALIGNMENT);
            button.addActionListener(e -> select(name));
            fileButtons[i] = button;
            list.add(button);
            list.add(Box.createVerticalStrut(4));
        }
        list.add(Box.createVerticalGlue());
        listCard.add(list, BorderLayout.CENTER);

        JLabel hint = new JLabel(Theme.html("Every change is written to these files "
                + "immediately. Restart the app and it reloads them.", 230));
        hint.setFont(Theme.SMALL);
        hint.setForeground(Theme.MUTED);
        listCard.add(hint, BorderLayout.SOUTH);
        body.add(listCard, BorderLayout.WEST);

        RoundedPanel previewCard = new RoundedPanel(16, Color.WHITE, Theme.LINE);
        previewCard.setLayout(new BorderLayout(0, 8));
        previewCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        fileTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        fileTitle.setForeground(Theme.INK);
        fileMeta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        fileMeta.setForeground(Theme.MUTED);
        header.add(fileTitle, BorderLayout.WEST);
        header.add(fileMeta, BorderLayout.EAST);
        previewCard.add(header, BorderLayout.NORTH);

        preview.setCaretColor(Theme.INK);
        preview.setForeground(new Color(0x2C3E50));
        preview.setBackground(new Color(0xFAFCFF));
        JScrollPane scroll = Theme.scroll(preview);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(0xE6EDF7), 1, true));
        scroll.getViewport().setBackground(new Color(0xFAFCFF));
        previewCard.add(scroll, BorderLayout.CENTER);
        body.add(previewCard, BorderLayout.CENTER);
        return body;
    }

    private void select(String fileName) {
        selected = fileName;
        loadPreview();
    }

    private void saveNow() {
        try {
            shell.facade().saveNow();
            shell.toast("All tables saved to the data folder", true);
            refresh();
        } catch (LearningException ex) {
            Dialogs.error(this, ex);
        }
    }

    private void loadPreview() {
        try {
            String text = shell.facade().getStore().readRaw(selected);
            preview.setText(text);
            preview.setCaretPosition(0);
            fileTitle.setText(selected);
            fileMeta.setText(shell.facade().getStore().countRecords(selected) + " records  |  "
                    + shell.facade().getStore().describeSize(selected));
        } catch (DataFileException ex) {
            preview.setText("Cannot read " + selected + ": " + ex.getMessage());
        }
        for (int i = 0; i < fileButtons.length; i++) {
            boolean active = fileNames[i].equals(selected);
            fileButtons[i].setKind(active ? FlatButton.Kind.SOFT : FlatButton.Kind.GHOST);
            fileButtons[i].setText(recordLabel(fileNames[i]));
        }
        preview.revalidate();
        preview.repaint();
    }

    private String recordLabel(String fileName) {
        try {
            return fileName + "   (" + shell.facade().getStore().countRecords(fileName) + ")";
        } catch (DataFileException ex) {
            return fileName + "   (missing)";
        }
    }
    @Override
    public void refresh() {
        loadPreview();
    }

    @Override
    public String title() {
        return "Data files";
    }

    @Override
    public String subtitle() {
        return "Plain text persistence: one record per line, reloaded when the app starts";
    }
}
