package tutor.ui;

import tutor.data.TextStore;
import tutor.exception.LearningException;
import tutor.service.TutorFacade;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Entry point of the desktop application. */
public final class Application {

    private Application() {
    }

    public static void main(String[] args) {
        Theme.install();

        Path dataDir = Paths.get("data");
        boolean reset = false;
        for (int i = 0; i < args.length; i++) {
            if ("--reset".equals(args[i])) {
                reset = true;
            } else if (!args[i].startsWith("--")) {
                dataDir = Paths.get(args[i]);
            }
        }

        TutorFacade facade = new TutorFacade(new TextStore(dataDir));
        try {
            facade.initialize();
            if (reset) {
                facade.resetDemoData();
            }
        } catch (LearningException ex) {
            JOptionPane.showMessageDialog(null,
                    "The application could not start:\n" + ex.getMessage(), "StudyMate",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        final TutorFacade ready = facade;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame(ready);
                frame.setVisible(true);
            }
        });
    }
}
