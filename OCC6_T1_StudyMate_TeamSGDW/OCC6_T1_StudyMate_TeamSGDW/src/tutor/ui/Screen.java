package tutor.ui;

/** Every navigable screen exposes a refresh hook and its header text. */
public interface Screen {

    void refresh();

    String title();

    String subtitle();
}
