/* MenuPane */

import javafx.scene.layout.VBox;

public class MenuPane extends VBox
{
  // Constructor
  public MenuPane()
  {
    super();
    
    this.getChildren().addAll(new ExitIcon());
    this.setMaxSize(0, 150);
    this.setStyle("-fx-background-color: grey; -fx-opacity: 0.8;");
  }
}