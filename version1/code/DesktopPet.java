/* Runs Application */

/*
 * EXPLANATION (added for learning; behaviour unchanged):
 *
 * This file builds the application WINDOW with JavaFX.
 *
 * JavaFX concepts (outside in):
 *   Stage (the window)  ->  Scene (the content inside it)  ->  root Node (here: CharacterPane)
 *
 * Lifecycle: JavaFX calls start(Stage) once when the application opens.
 */

import java.io.File;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

// "extends Application" turns this class into a JavaFX application.
public class DesktopPet extends Application
{
  // start() is called automatically by JavaFX. primaryStage is the main window it created for us.
  public void start(Stage primaryStage)
  {
    // Create the character. The variable has the parent type (CharacterPane) but holds a
    // TaraPane (child type): this is polymorphism. To use another character, change this line.
    CharacterPane chara = new TaraPane();
    
    // The Scene is the window content; the character is its root.
    // WEAKNESS: a Scene's default background is WHITE. To make the window truly see-through you
    // also need scene.setFill(Color.TRANSPARENT). Version 2 fixes this.
    Scene scene = new Scene(chara);
    
    primaryStage.setTitle("DesktopPet");
    // WEAKNESS: the position is hard-coded (1030, 520), so it is wrong on other screen sizes.
    // Version 2 computes the position from the real screen size.
    primaryStage.setX(1030);
    primaryStage.setY(520);
    primaryStage.setScene(scene);
    // The icon is loaded through a relative file path ("../src/..."): it only works when you
    // run from the version1/code folder. Version 2 uses getResource() and works from anywhere.
    primaryStage.getIcons().add(new Image(new File(chara.getUrl() + "icon.png/").toURI().toString()));
    // TRANSPARENT: no border and no title bar (must be called before show()).
    primaryStage.initStyle(StageStyle.TRANSPARENT);
    primaryStage.show();
  }
  
  // launch() starts JavaFX, which then calls start() above.
  public static void main(String[] args)
  {
    launch(args);
  }
}
