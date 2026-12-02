package pennywise;

/** Something shown as one of the four tabs. */
public interface Page {
    javafx.scene.layout.Pane getRoot();
    void refresh();
}
