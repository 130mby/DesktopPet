/* CharacterPane */

import java.io.File;
import java.time.LocalTime;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.layout.StackPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class CharacterPane extends StackPane
{
  // source url
  // (main actions: idle0, rest, hover, call0, restCall, pet0, restPet)
  protected String url;
  
  // Display Action
  protected ImageView action;
  
  // Display Menu
  protected MenuPane menu;
  
  // Interactive Area
  private Rectangle bg;
  protected Circle interact;
  
  // Animation Variables
  private int frame = 0;
  private Timeline timeline;
  private boolean clock;  // (false = night, true = day)
  private EventHandler<ActionEvent> current;
  
  // Constructor
  public CharacterPane()
  {
    super();
    
    // Gets character folder source
    this.url = "../src/chara/null/";
    
    // Checks for daytime/nighttime upon starting
    this.clock = (LocalTime.now().getHour() < 19) ? true : false;
    
    // Creates a transparent background
    this.bg = new Rectangle(0, 0, 250, 150);
    this.bg.setOpacity(0.0);
    this.getChildren().add(bg);
    
    // Displays character and its action
    this.action = new ImageView();
    this.getChildren().add(action);
    
    // Creates area for user to interact with character
    this.interact = new Circle();
    this.interact.centerXProperty().bind(this.widthProperty().divide(2));
    this.interact.centerYProperty().bind(this.heightProperty().divide(2));
    this.interact.setRadius(40);
    this.interact.setOpacity(0.0);
    this.getChildren().add(interact);
    
    // Creates a hidden menu
    this.menu = new MenuPane();
    this.getChildren().add(menu);
    this.menu.managedProperty().bind(this.menu.visibleProperty());
    this.menu.setVisible(false);
    this.menu.setTranslateX(-110);
    
    // Plays animation upon starting the program
    if (clock) playAnimation(idle0, -1, null);
    else playAnimation(rest, -1, null);
    
    // Hooks events together
    this.setOnMouseEntered(e -> 
    {
      if (clock) playAnimation(idle0, -1, null);
      else playAnimation(rest, -1, null);
    });
    
    this.setOnMouseExited(e ->
    {
      if (this.menu.isVisible()) this.menu.setVisible(false);
    });
    
    this.interact.setOnMouseEntered(e -> 
    {
      if (clock) playAnimation(hover, -1, null); 
    });
    
    this.interact.setOnMouseExited(e ->
    {
      if (clock) playAnimation(idle0, -1, null); 
    });
    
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
    
    this.interact.setOnMouseDragged(e -> 
    {
      if (clock && this.current != pet0) playAnimation(pet0, -1, null);
      else if (!clock && this.current != restPet) playAnimation(restPet, -1, null);
    });
    
    this.interact.setOnMouseReleased(e -> 
    {
      if (clock && this.current == pet0) playAnimation(hover, -1, null);
      else if (!clock && this.current == restPet) playAnimation(rest, -1, null);
    });
  }
  
  // Methods
  
  public void setFrame(int n) { this.frame = n; }
  
  public void setUrl(String str) { this.url = str; }
  public String getUrl() { return this.url; }
  
  public void playAnimation(EventHandler<ActionEvent> handler,
                            int cycles, Runnable onFinished)
  {
    if (this.timeline != null)
    {
      this.timeline.stop();
      this.timeline.getKeyFrames().clear();
      this.timeline.setOnFinished(null);
      this.timeline = null;
    }
    
    this.current = handler;
    this.frame = 0;
    
    handler.handle(null);
    
    this.timeline = new Timeline(new KeyFrame(Duration.millis(125), handler));
    this.timeline.setCycleCount(cycles);
    this.timeline.setAutoReverse(false);
    
    if (onFinished != null)
      this.timeline.setOnFinished(e -> onFinished.run());
      
    this.timeline.play();
  }
    
  // Main Actions
    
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