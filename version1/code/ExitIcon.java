/* Exit Button */

/*
 * EXPLANATION (added for learning; behaviour unchanged):
 *
 * The exit button = an ImageView (displays a picture) with mouse handlers attached.
 */

import java.io.File;
import javafx.application.Platform;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ExitIcon extends ImageView
{
  // The hint shown when the mouse hovers over the icon.
  private Tooltip tooltip;

  // Constructor
  public ExitIcon()
  {
    super();
    
    // WEAKNESS: the relative path "../src/icon/..." depends on the folder you run from.
    this.setImage(new Image(new File("../src/icon/exitIcon.png").toURI().toString()));
    
    // Press effect: fade while the button is held, back to normal on release.
    this.setOnMousePressed(e -> this.setOpacity(0.8));
    this.setOnMouseReleased(e -> this.setOpacity(1.0));
    // Platform.exit() closes the JavaFX application.
    // "e -> ..." is a lambda expression: "when event e happens, do ...".
    this.setOnMouseClicked(e -> Platform.exit());
    
    this.tooltip = new Tooltip("Exit App");
    Tooltip.install(this, tooltip);
  }
}
