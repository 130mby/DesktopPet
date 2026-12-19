package com.desktoppet.pet;

import com.desktoppet.AppConfig;
import com.desktoppet.ui.MenuPane;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

/**
 * The character's UI and behaviour: shows the image, reacts to the mouse, switches day/night
 * automatically.
 *
 * <p>This is the rewrite of version1's {@code CharacterPane}. Main differences:
 * <ul>
 *   <li>Uses {@link PetState} + {@link TimeOfDay} instead of 7 handlers and the {@code clock} flag.</li>
 *   <li>Every state change goes through ONE method, {@link #show(PetState)} => easy to follow,
 *       fewer bugs.</li>
 *   <li>Re-checks day/night every minute (version1 checked once, when the app started).</li>
 *   <li>Fixes the "stuck in hover pose" bug: after being called, the character returns to the
 *       right state depending on whether the mouse is still over it.</li>
 *   <li>No more wrong initialisation order: the images are passed into the constructor, not
 *       "set later".</li>
 * </ul>
 *
 * <p>{@link StackPane} stacks its nodes ON TOP of each other, centred: image (bottom) ->
 * interaction circle -> menu (top).
 */
public final class PetView extends StackPane {

  private final PetSprites sprites;
  private final AnimationPlayer player;
  private final Circle hitArea;
  private final MenuPane menu;
  private final Timeline clockWatcher;

  private PetState state = PetState.IDLE;
  private TimeOfDay timeOfDay = TimeOfDay.now();

  public PetView(PetSprites sprites) {
    this.sprites = sprites;

    // --- Size: fixed to exactly one image frame ---
    setPrefSize(AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
    // Let the whole rectangle (even the transparent parts) receive mouse enter/exit events.
    setPickOnBounds(true);

    // --- The character image ---
    ImageView image = new ImageView();
    // The image ignores the mouse; only the centre circle "interacts". This stops two nodes
    // from competing for events.
    image.setMouseTransparent(true);
    this.player = new AnimationPlayer(image);

    // --- Interaction area: an invisible circle in the middle ---
    // A StackPane centres all its children by itself, so we do NOT need to bind coordinates
    // like version1 did. Opacity 0 = invisible but still receives the mouse (unlike
    // setVisible(false), which does not).
    this.hitArea = new Circle(AppConfig.HIT_RADIUS);
    hitArea.setOpacity(0.0);

    // --- The hidden menu on the left ---
    this.menu = new MenuPane();
    menu.setVisible(false);
    StackPane.setAlignment(menu, Pos.CENTER_LEFT); // replaces the "magic number" setTranslateX(-110)

    getChildren().addAll(image, hitArea, menu);

    registerMouseHandlers();

    // --- Clock: every minute, check whether day/night has changed ---
    this.clockWatcher = new Timeline(new KeyFrame(AppConfig.CLOCK_CHECK_INTERVAL, e -> refreshTimeOfDay()));
    clockWatcher.setCycleCount(Timeline.INDEFINITE);
    clockWatcher.play();

    show(PetState.IDLE);
  }

  /** Stops every timer. Call this when the application closes. */
  public void stop() {
    player.stop();
    clockWatcher.stop();
  }

  // ------------------------------------------------------------------ mouse

  private void registerMouseHandlers() {
    // Mouse enters the window area: the character stands still (or sleeps). Mouse leaves the
    // window: close the menu.
    setOnMouseEntered(e -> show(PetState.IDLE));
    setOnMouseExited(e -> menu.setVisible(false));

    // Mouse enters/leaves the centre circle => HOVER / IDLE. (At night both map to "rest", so
    // AnimationPlayer sees the same animation and does not restart it: the character keeps
    // sleeping undisturbed.)
    hitArea.setOnMouseEntered(e -> show(PetState.HOVER));
    hitArea.setOnMouseExited(e -> show(PetState.IDLE));

    hitArea.setOnMouseClicked(this::onClicked);
    hitArea.setOnMouseDragged(e -> startPetting());
    hitArea.setOnMouseReleased(e -> stopPetting());
  }

  private void onClicked(MouseEvent e) {
    // isStillSincePress(): true if the mouse did NOT move between press and release => a real
    // "click". If it moved, it was a drag, i.e. "petting" (handled in startPetting), not a click.
    if (!e.isStillSincePress()) {
      return;
    }
    state = PetState.CALL;
    // Play the "call" animation once, then return to the appropriate resting state.
    player.playOnce(sprites.get(PetState.CALL, timeOfDay), () -> show(restingState()));
    menu.setVisible(!menu.isVisible()); // toggle the menu
  }

  private void startPetting() {
    if (state != PetState.PET) {
      show(PetState.PET);
    }
  }

  private void stopPetting() {
    if (state == PetState.PET) {
      show(restingState());
    }
  }

  // ------------------------------------------------------------------ state

  /**
   * The "resting" state that matches where the mouse is right now:
   * mouse over the character -> HOVER, otherwise -> IDLE.
   * (Version1 always went back to HOVER, so it got stuck in that pose once the mouse had left.)
   */
  private PetState restingState() {
    return hitArea.isHover() ? PetState.HOVER : PetState.IDLE;
  }

  /** The ONE place that changes a looping state: remembers the state and plays its animation. */
  private void show(PetState newState) {
    state = newState;
    player.loop(sprites.get(newState, timeOfDay));
  }

  /** If day/night has just changed, update it and switch to the new image set. */
  private void refreshTimeOfDay() {
    TimeOfDay now = TimeOfDay.now();
    if (now == timeOfDay) {
      return;
    }
    timeOfDay = now;
    // While CALL (play-once) is running let it finish; when it ends it will use the new images.
    if (state != PetState.CALL) {
      show(state);
    }
  }
}
