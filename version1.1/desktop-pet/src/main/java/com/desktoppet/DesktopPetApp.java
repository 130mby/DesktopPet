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

public class DesktopPetApp extends Application
{
    private static final Logger LOG = Logger.getLogger(DesktopPetApp.class.getName());

    private PetView pet;

    @Override
    public void start(Stage stage)
    {
        String character = getParameters().getNamed().getOrDefault("character", AppConfig.DEFAULT_CHARACTER);

        PetSprites sprites;
        try
        {
            sprites = PetSprites.load(character);
        }
        catch (IllegalStateException ex)
        {
            LOG.log(Level.SEVERE, "Cannot start character '" + character + "'", ex);
            Platform.exit();
            return;
        }

        pet = new PetView(sprites);

        Scene scene = new Scene(pet, Color.TRANSPARENT);
        
        stage.setTitle("DesktopPet");
        stage.getIcons().add(sprites.icon());
        stage.initStyle(StageStyle.TRANSPARENT);
        stage.setScene(scene);
        stage.setAlwaysOnTop(true);
        placeBottomRight(stage);
        stage.show();
    }

    @Override
    public void stop()
    {
        if (pet != null)
        {
            pet.stop();
        }
    }

    private static void placeBottomRight(Stage stage)
    {
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        stage.setX(area.getMaxX() - AppConfig.WINDOW_WIDTH - AppConfig.SCREEN_MARGIN);
        stage.setY(area.getMaxY() - AppConfig.WINDOW_HEIGHT - AppConfig.SCREEN_MARGIN);
    }
}
