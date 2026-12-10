package tutor.tools;

import tutor.data.TextStore;
import tutor.exception.LearningException;
import tutor.model.MultipleChoiceQuestion;
import tutor.model.Student;
import tutor.service.TutorFacade;
import tutor.ui.AddQuestionDialog;
import tutor.ui.AppShell;
import tutor.ui.BankPanel;
import tutor.ui.Dialogs;
import tutor.ui.MainFrame;
import tutor.ui.PracticePanel;
import tutor.ui.ProgressPanel;
import tutor.ui.Theme;
import tutor.ui.TutorPanel;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Drives the real application and saves the report screenshots.
 * Usage: java tutor.tools.ScreenshotTool [dataDir] [outputDir]
 */
public final class ScreenshotTool {

    private ScreenshotTool() {
    }

    public static void main(String[] args) throws Exception {
        final Path dataDir = Paths.get(args.length > 0 ? args[0] : "data");
        final Path outDir = Paths.get(args.length > 1 ? args[1] : "docs/screenshots");
        Files.createDirectories(outDir);

        Theme.install();
        final TutorFacade facade = new TutorFacade(new TextStore(dataDir));
        facade.initialize();

        final MainFrame[] holder = new MainFrame[1];
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                holder[0] = new MainFrame(facade);
                holder[0].setVisible(true);
            }
        });
        final MainFrame frame = holder[0];
        final AppShell shell = (AppShell) frame.getContentPane();
        settle();

        capture(frame.getContentPane(), outDir, "01_dashboard.png");
        System.out.println("dashboard");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.showScreen("practice");
            }
        });
        settle();
        capture(frame.getContentPane(), outDir, "02_practice_setup.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                ((PracticePanel) shell.screenAt(1)).startForDemo("T01", 5);
            }
        });
        settle();
        capture(frame.getContentPane(), outDir, "03_quiz_question.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                ((PracticePanel) shell.screenAt(1)).answerForDemo("A");
            }
        });
        settle();
        capture(frame.getContentPane(), outDir, "04_quiz_feedback.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                ((PracticePanel) shell.screenAt(1)).completeForDemo();
            }
        });
        settle();
        capture(frame.getContentPane(), outDir, "05_quiz_summary.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.showScreen("bank");
                ((BankPanel) shell.screenAt(2)).selectQuestion("Q014");
            }
        });
        settle();
        clearStatus(shell);
        capture(frame.getContentPane(), outDir, "06_question_bank.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.showScreen("tutor");
                ((TutorPanel) shell.screenAt(3)).send("What does the final keyword do?");
            }
        });
        settle();
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                ((TutorPanel) shell.screenAt(3)).askAbout("Q014");
            }
        });
        settle();
        capture(frame.getContentPane(), outDir, "07_tutor.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.showScreen("progress");
                ((ProgressPanel) shell.screenAt(4)).explainForDemo("A-1007");
            }
        });
        settle();
        clearStatus(shell);
        capture(frame.getContentPane(), outDir, "08_progress.png");

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.showScreen("data");
            }
        });
        settle();
        clearStatus(shell);
        capture(frame.getContentPane(), outDir, "09_data_files.png");

        captureError(outDir, "10_error_questions.png", new ErrorFactory() {
            @Override
            public void produce() throws LearningException {
                Student student = facade.defaultStudent();
                facade.startQuiz(student, "T04", 15, null);
            }
        });
        captureError(outDir, "11_error_permission.png", new ErrorFactory() {
            @Override
            public void produce() throws LearningException {
                facade.addQuestion(null, new MultipleChoiceQuestion("Q900", "T01",
                        tutor.model.Difficulty.EASY, "Test question?", "N01", "Because.",
                        new String[] {"a", "b", "c", "d"}, new String[] {"", "", "", ""}, 'A'));
            }
        });

        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                frame.dispose();
            }
        });
        System.out.println("screenshots written to " + outDir.toAbsolutePath());
        System.out.println("attempts=" + facade.recentAttempts(20).length);
        System.exit(0);
    }

    private interface ErrorFactory {
        void produce() throws LearningException;
    }

    private static void captureError(Path outDir, String name, ErrorFactory factory)
            throws Exception {
        LearningException caught = null;
        try {
            factory.produce();
        } catch (LearningException ex) {
            caught = ex;
        }
        if (caught == null) {
            System.out.println("no exception for " + name);
            return;
        }
        final Dialogs.MessageDialog dialog = Dialogs.buildErrorDialog(caught);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                dialog.setModal(false);
                dialog.setVisible(true);
                dialog.pack();
                dialog.validate();
            }
        });
        settle();
        capture(dialog.getContentPane(), outDir, name);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                dialog.dispose();
            }
        });
        System.out.println("captured " + name + " (" + caught.getClass().getSimpleName() + ")");
    }

    private static void clearStatus(AppShell shell) throws Exception {
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                shell.clearStatus();
            }
        });
    }

    private static void settle() throws Exception {
        Thread.sleep(420);
        SwingUtilities.invokeAndWait(new Runnable() {
            @Override
            public void run() {
                // flush the event queue
            }
        });
        Thread.sleep(140);
    }

    private static void capture(Component component, Path outDir, String name)
            throws Exception {
        int width = Math.max(component.getWidth(), 400);
        int height = Math.max(component.getHeight(), 300);
        double scale = Theme.uiScale() > 1.0 ? Theme.uiScale() : 1.5;
        BufferedImage image = new BufferedImage((int) (width * scale), (int) (height * scale),
                BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(java.awt.Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING,
                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.scale(scale, scale);
        component.printAll(g);
        g.dispose();
        ImageIO.write(trimWhiteBottom(image), "png", new File(outDir.toFile(), name));
    }

    private static BufferedImage trimWhiteBottom(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int lastPainted = height - 1;
        while (lastPainted > 0) {
            boolean blank = true;
            for (int x = 0; x < width; x += 3) {
                if ((image.getRGB(x, lastPainted) & 0xFFFFFF) != 0xFFFFFF) {
                    blank = false;
                    break;
                }
            }
            if (!blank) {
                break;
            }
            lastPainted--;
        }
        int newHeight = Math.min(height, lastPainted + 24);
        return newHeight >= height ? image : image.getSubimage(0, 0, width, newHeight);
    }
}
