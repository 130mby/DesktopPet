package com.desktoppet;

import com.desktoppet.pet.PetSprites;
import com.desktoppet.pet.PetView;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * The main JavaFX application class. Its ONLY job: build the window and put the character in it.
 * All character logic lives in {@link PetView}.
 *
 * <p><b>"One class, one job":</b> this class knows nothing about animation or the mouse. To change
 * how the window looks, edit it here; to change how the character behaves, edit PetView.
 *
 * <p><b>JavaFX lifecycle:</b> {@code init()} -> {@code start(stage)} -> (app runs) -> {@code stop()}.
 * We override {@code start} to build the UI and {@code stop} to clean up.
 */
public class DesktopPetApp extends Application {

  private static final Logger LOG = Logger.getLogger(DesktopPetApp.class.getName());

  private PetView pet;

  @Override // @Override tells the compiler "I mean to override a parent method" (a typo in the name becomes an error)
  public void start(Stage stage) {
    // Lets you pick the character at launch:  mvn javafx:run -Djavafx.args="--character=tara"
    String character = getParameters().getNamed().getOrDefault("character", AppConfig.DEFAULT_CHARACTER);

    PetSprites sprites;
    try {
      // Load ALL images once, here. Missing images fail loudly and clearly at startup.
      sprites = PetSprites.load(character);
    } catch (IllegalStateException ex) {
      LOG.log(Level.SEVERE, "Cannot start character '" + character + "'", ex);
      Platform.exit();
      return;
    }

    pet = new PetView(sprites);

    // IMPORTANT: a Scene's default background is WHITE. StageStyle.TRANSPARENT only makes the
    // window "capable of being transparent"; we must also set the fill to TRANSPARENT to really
    // see through it.
    Scene scene = new Scene(pet, Color.TRANSPARENT);

    stage.setTitle("DesktopPet");
    stage.getIcons().add(sprites.icon());
    stage.initStyle(StageStyle.TRANSPARENT); // must be called BEFORE show()
    stage.setAlwaysOnTop(true);              // stay above other windows, like a real desktop pet
    stage.setScene(scene);
    placeBottomRight(stage);
    stage.show();
  }

  @Override
  public void stop() {
    // Stop the timers before quitting, to shut down cleanly.
    if (pet != null) {
      pet.stop();
    }
  }

  /**
   * Places the window at the bottom-right corner of the primary screen.
   *
   * <p>Version1 hard-coded (1030, 520), which is wrong on smaller/larger screens. Here we ask the
   * operating system for the visible area (visual bounds = minus the menu bar/Dock) and compute
   * the position from it.
   */
  private static void placeBottomRight(Stage stage) {
    Rectangle2D area = Screen.getPrimary().getVisualBounds();
    stage.setX(area.getMaxX() - AppConfig.WINDOW_WIDTH - AppConfig.SCREEN_MARGIN);
    stage.setY(area.getMaxY() - AppConfig.WINDOW_HEIGHT - AppConfig.SCREEN_MARGIN);
  }
}
