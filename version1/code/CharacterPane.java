/* CharacterPane */

/*
 * OVERVIEW (added for learning; behaviour unchanged):
 *
 * This is the most important class. It is a StackPane (a container that stacks its children
 * on top of each other, centred) and does 3 things:
 *   1. Displays the character image (the ImageView "action").
 *   2. Runs the animation: swaps the image 8 times per second (a Timeline, every 125ms).
 *   3. Reacts to the mouse: enter / exit / click / drag.
 *
 * Image folder convention:  <url>/<action name>/<frame number>.png
 *   (e.g. ../src/chara/tara/idle0/3.png)
 *
 * MAIN WEAKNESSES (all fixed in version2; see DANH_GIA_DU_AN.md for the reasons):
 *   - Loads the image from disk on EVERY frame (wasteful).
 *   - Hard-coded frame counts (% 9, % 8 ...) and 7 nearly identical handlers (copy-paste).
 *   - A boolean flag "clock" and many scattered if (clock) checks.
 *   - Day/night is computed only once, when the app starts.
 *   - One class does too many jobs (animation + mouse + menu + state).
 */

import java.io.File;
import java.time.LocalTime;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;     // (this import is unused and should be removed)
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class CharacterPane extends StackPane
{
  // source url
  // (main actions: idle0, rest, hover, call0, restCall, pet0, restPet)
  // "protected": subclasses (TaraPane) may use it; code outside the class hierarchy may not.
  protected String url;

  // Display Action
  // ImageView = a node that shows one picture. Every 125ms we swap its image -> animation.
  protected ImageView action;

  // Display Menu
  protected MenuPane menu;

  // Interactive Area
  // bg: an invisible 250x150 rectangle, only there to give the pane its size.
  // interact: an invisible circle in the middle; only the mouse touching it counts as
  //           "interacting with the character".
  private Rectangle bg;
  protected Circle interact;

  // Animation Variables
  private int frame = 0;            // which frame image is currently shown
  private Timeline timeline;        // the timer that plays the animation
  private boolean clock;  // (false = night, true = day)  <- the name "clock" is confusing; "isDaytime" would be clearer
  private EventHandler<ActionEvent> current;  // the animation currently playing (used to compare states)

  // Constructor
  public CharacterPane()
  {
    super();   // call the constructor of StackPane (the parent class)

    // Gets character folder source
    // A placeholder value; the subclass TaraPane calls setUrl() AFTER this constructor has
    // finished (see the note about the initialisation-order bug in TaraPane.java).
    this.url = "../src/chara/null/";

    // Checks for daytime/nighttime upon starting
    // Before 19:00 = daytime (true). "cond ? true : false" is redundant; "cond" alone is enough.
    // This is computed only ONCE, so if the app runs past 19:00 the character never goes to sleep.
    this.clock = (LocalTime.now().getHour() < 19) ? true : false;

    // Creates a transparent background
    // Opacity 0 = invisible but still takes up space, which gives the pane its 250x150 size.
    this.bg = new Rectangle(0, 0, 250, 150);
    this.bg.setOpacity(0.0);
    this.getChildren().add(bg);

    // Displays character and its action
    this.action = new ImageView();
    this.getChildren().add(action);

    // Creates area for user to interact with character
    // bind(...): the circle's centre always stays in the middle of the pane, even if the pane
    // is resized. (A StackPane already centres its children, so the bind is actually unnecessary.)
    this.interact = new Circle();
    this.interact.centerXProperty().bind(this.widthProperty().divide(2));
    this.interact.centerYProperty().bind(this.heightProperty().divide(2));
    this.interact.setRadius(40);
    this.interact.setOpacity(0.0);
    this.getChildren().add(interact);

    // Creates a hidden menu
    // managedProperty bound to visibleProperty: a hidden menu takes no space in the layout.
    // setTranslateX(-110): shifts the menu 110px to the left (a "magic number").
    this.menu = new MenuPane();
    this.getChildren().add(menu);
    this.menu.managedProperty().bind(this.menu.visibleProperty());
    this.menu.setVisible(false);
    this.menu.setTranslateX(-110);

    // Plays animation upon starting the program
    // -1 = repeat forever (Timeline.INDEFINITE); null = nothing to do when it finishes.
    if (clock) playAnimation(idle0, -1, null);
    else playAnimation(rest, -1, null);

    // Hooks events together
    // ---- Attach the mouse events. "e -> {...}" is a lambda: code that runs when the event happens ----

    // Mouse enters the window area: go back to standing still (day) / sleeping (night).
    this.setOnMouseEntered(e ->
    {
      if (clock) playAnimation(idle0, -1, null);
      else playAnimation(rest, -1, null);
    });

    // Mouse leaves the window: close the menu automatically.
    this.setOnMouseExited(e ->
    {
      if (this.menu.isVisible()) this.menu.setVisible(false);
    });

    // Mouse enters the centre circle: play the "hover" animation (daytime only; at night the
    // character keeps sleeping).
    this.interact.setOnMouseEntered(e ->
    {
      if (clock) playAnimation(hover, -1, null);
    });

    // Mouse leaves the circle: back to standing still.
    this.interact.setOnMouseExited(e ->
    {
      if (clock) playAnimation(idle0, -1, null);
    });

    // Click: play the "call" animation once, then return to hover/rest, and toggle the menu.
    // isStillSincePress(): true if the mouse did NOT move between press and release
    // => this tells a "click" apart from a "drag". A very nice detail.
    // 4 and 20 are the frame counts of call0 and restCall (hard-coded - if the number of
    // images changes you must remember to update them here).
    // WEAKNESS: it always returns to "hover" afterwards, even if the mouse has already left
    // the character -> the character gets stuck in the hover pose.
    this.interact.setOnMouseClicked(e ->
    {
      if (clock && e.isStillSincePress())
      {
        playAnimation(call0, 4, () -> playAnimation(hover, -1, null));
        if (this.menu.isVisible()) this.menu.setVisible(false);
        else this.menu.setVisible(true);
      }
      else if (!clock && e.isStillSincePress())
      {
        playAnimation(restCall, 20, () -> playAnimation(rest, -1, null));
        if (this.menu.isVisible()) this.menu.setVisible(false);
        else this.menu.setVisible(true);
      }
    });

    // Dragging the mouse over the character = "petting". The condition "current != pet0" makes
    // the animation START only once, instead of restarting every time the mouse moves a pixel.
    this.interact.setOnMouseDragged(e ->
    {
      if (clock && this.current != pet0) playAnimation(pet0, -1, null);
      else if (!clock && this.current != restPet) playAnimation(restPet, -1, null);
    });

    // Mouse released: petting ends, return to hover (day) / rest (night).
    this.interact.setOnMouseReleased(e ->
    {
      if (clock && this.current == pet0) playAnimation(hover, -1, null);
      else if (!clock && this.current == restPet) playAnimation(rest, -1, null);
    });
  }

  // Methods

  // Getter/Setter: methods to read / write a private/protected field from outside.
  // (setFrame is never used by anyone - dead code.)
  public void setFrame(int n) { this.frame = n; }

  public void setUrl(String str) { this.url = str; }
  public String getUrl() { return this.url; }

  /**
   * Plays an animation.
   *
   * @param handler    the code that "shows the next frame" (one of the 7 handlers below)
   * @param cycles     how many times to repeat; -1 = forever
   * @param onFinished what to do when it finishes (may be null)
   */
  public void playAnimation(EventHandler<ActionEvent> handler,
                            int cycles, Runnable onFinished)
  {
    // Stop and clean up the old Timeline first, so two animations never run on top of each
    // other. (Done correctly!)
    if (this.timeline != null)
    {
      this.timeline.stop();
      this.timeline.getKeyFrames().clear();
      this.timeline.setOnFinished(null);
      this.timeline = null;
    }

    this.current = handler;
    this.frame = 0;

    // Show the first frame immediately (handler.handle(null) runs it once by hand).
    handler.handle(null);

    // A 125ms KeyFrame: every 125ms the handler runs once => switch to the next frame image.
    this.timeline = new Timeline(new KeyFrame(Duration.millis(125), handler));
    this.timeline.setCycleCount(cycles);
    this.timeline.setAutoReverse(false);

    if (onFinished != null)
      this.timeline.setOnFinished(e -> onFinished.run());

    this.timeline.play();
  }

  // Main Actions
  //
  // THE SEVEN HANDLERS BELOW ARE NEARLY IDENTICAL (copy-paste code). Each one:
  //   1) loads the image <url>/<name>/<frame>.png from DISK (every 125ms! very wasteful),
  //   2) increments frame and applies "% frame count" to wrap around (the count is hard-coded).
  // The % operator (remainder): (frame + 1) % 9 produces the sequence 0,1,2,...,8,0,1,...
  // The handlers are public fields, so any code can modify them - they should be private.
  // Version 2 replaces all 7 with the Animation class (loads images once, counts frames itself).

  public EventHandler<ActionEvent> idle0 = e ->
  {
    action.setImage(new Image(new File(url + "idle0/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 9;
  };

  public EventHandler<ActionEvent> rest = e ->
  {
    action.setImage(new Image(new File(url + "rest/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 8;
  };

  public EventHandler<ActionEvent> hover = e ->
  {
    action.setImage(new Image(new File(url + "hover/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 7;
  };

  public EventHandler<ActionEvent> call0 = e ->
  {
    action.setImage(new Image(new File(url + "call0/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 4;
  };

  public EventHandler<ActionEvent> restCall = e ->
  {
    action.setImage(new Image(new File(url + "restCall/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 20;
  };

  public EventHandler<ActionEvent> pet0 = e ->
  {
    action.setImage(new Image(new File(url + "pet0/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 4;
  };

  public EventHandler<ActionEvent> restPet = e ->
  {
    action.setImage(new Image(new File(url + "restPet/" + frame + ".png/").toURI().toString()));
    frame = (frame + 1) % 7;
  };
}
