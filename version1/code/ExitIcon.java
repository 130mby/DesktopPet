/* Exit Button */

import java.io.File;
import javafx.application.Platform;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ExitIcon extends ImageView
{
  private Tooltip tooltip;

  // Constructor
  public ExitIcon()
  {
    super();
    
    this.setImage(new Image(new File("../src/icon/exitIcon.png").toURI().toString()));
    
    this.setOnMousePressed(e -> this.setOpacity(0.8));
    this.setOnMouseReleased(e -> this.setOpacity(1.0));
    this.setOnMouseClicked(e -> Platform.exit());
    
    this.tooltip = new Tooltip("Exit App");
    Tooltip.install(this, tooltip);
  }
}