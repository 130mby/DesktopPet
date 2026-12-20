/* MenuPane */

/*
 * EXPLANATION (added for learning; behaviour unchanged):
 *
 * A vertical menu (VBox stacks its children top to bottom). It currently holds only the exit
 * button (ExitIcon). To add a button, add it to getChildren().addAll(...) below.
 */

import javafx.scene.layout.VBox;

public class MenuPane extends VBox
{
  // Constructor
  public MenuPane()
  {
    super();
    
    this.getChildren().addAll(new ExitIcon());
    // setMaxSize(0, 150): maximum height 150 (the window height). The width is 0, but in
    // practice it is still as wide as the icon because JavaFX never shrinks a node below the
    // minimum size of its content.
    this.setMaxSize(0, 150);
    // JavaFX CSS style. Note: "-fx-opacity: 0.8" also fades the icon inside; "150" and the
    // other numbers are "magic numbers" (see version2/AppConfig for how to name them).
    this.setStyle("-fx-background-color: grey; -fx-opacity: 0.8;");
  }
}
