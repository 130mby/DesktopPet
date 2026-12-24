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
import javafx.util.Duration;

public class PetView extends StackPane {

    private final PetSprites sprites;
    private final AnimationPlayer player;
    private final Circle hitArea;
    private final MenuPane menu;
    private final Timeline clockWatcher;

    private PetState state = PetState.IDLE;
    private TimeOfDay timeOfDay = TimeOfDay.now();

    public PetView(PetSprites sprites)
    {
        this.sprites = sprites;

        setPrefSize(AppConfig.WINDOW_WIDTH, AppConfig.WINDOW_HEIGHT);
        setPickOnBounds(true);

        ImageView image = new ImageView();
        image.setMouseTransparent(true);
        this.player = new AnimationPlayer(image);

        this.hitArea = new Circle(AppConfig.HIT_RADIUS);
        hitArea.setOpacity(0.0);

        this.menu = new MenuPane();
        menu.setVisible(false);
        StackPane.setAlignment(menu, Pos.CENTER_LEFT);

        getChildren().addAll(image, hitArea, menu);

        registerMouseHandlers();

        this.clockWatcher = new Timeline(new KeyFrame(Duration.minutes(1), e -> refreshTimeOfDay()));
        clockWatcher.setCycleCount(Timeline.INDEFINITE);
        clockWatcher.play();

        show(PetState.IDLE);
    }

    public void stop()
    {
        player.stop();
        clockWatcher.stop();
    }
    
    private void registerMouseHandlers()
    {
        setOnMouseEntered(e -> show(PetState.IDLE));
        setOnMouseExited(e -> menu.setVisible(false));

        hitArea.setOnMouseEntered(e -> show(PetState.HOVER));
        hitArea.setOnMouseExited(e -> show(PetState.IDLE));

        hitArea.setOnMouseClicked(this::onClicked);
        hitArea.setOnMouseDragged(e -> startPetting());
        hitArea.setOnMouseReleased(e -> stopPetting());
    }

    private void onClicked(MouseEvent e)
    {
        if (!e.isStillSincePress())
        {
            return;
        }

        state = PetState.CALL;

        player.playOnce(sprites.get(PetState.CALL, timeOfDay), () -> restingState());
        menu.setVisible(!menu.isVisible());
    }

    private void startPetting()
    {
        if (state != PetState.PET)
        {
            show(PetState.PET);
        }
    }

    private void stopPetting()
    {
        if (state == PetState.PET)
        {
            show(restingState());
        }
    }

    private PetState restingState()
    {
        return hitArea.isHover() ? PetState.HOVER : PetState.IDLE;
    }

    private void show(PetState newState)
    {
        state = newState;
        player.loop(sprites.get(newState, timeOfDay));
    }

    private void refreshTimeOfDay()
    {
        TimeOfDay now = TimeOfDay.now();

        if (now == timeOfDay)
        {
            return;
        }

        timeOfDay = now;
        if (state != PetState.CALL)
        {
            show(state);
        }
    }
}
