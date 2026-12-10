package tutor.ui;

import tutor.service.TutorFacade;

import javax.swing.JFrame;
import java.awt.Dimension;

/** Top level window; the whole interface lives inside AppShell. */
public class MainFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    public MainFrame(TutorFacade facade) {
        super("StudyMate | FOP Smart Quiz and Study Tutor");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(new AppShell(facade));
        setMinimumSize(new Dimension(1240, 780));
        setSize(1440, 900);
        setLocationRelativeTo(null);
    }
}
