/* Runs Application */

import java.io.File;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class DesktopPet extends Application
{
  public void start(Stage primaryStage)
  {
    CharacterPane chara = new TaraPane();
    
    Scene scene = new Scene(chara);
    
    primaryStage.setTitle("DesktopPet");
    primaryStage.setX(1030);
    primaryStage.setY(520);
    primaryStage.setScene(scene);
    primaryStage.getIcons().add(new Image(new File(chara.getUrl() + "icon.png/").toURI().toString()));
    primaryStage.initStyle(StageStyle.TRANSPARENT);
    primaryStage.show();
  }
  
  public static void main(String[] args)
  {
    launch(args);
  }
}