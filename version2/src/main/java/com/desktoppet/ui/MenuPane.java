package com.desktoppet.ui;

import com.desktoppet.AppConfig;
import javafx.scene.layout.VBox;

/**
 * A vertical menu on the left edge of the window. It currently holds only the exit button; to add
 * more buttons (switch character, settings...) add them in the constructor via
 * {@code getChildren()}.
 *
 * <p>{@link VBox} stacks its children vertically.
 */
public final class MenuPane extends VBox {

  public MenuPane() {
    getChildren().add(new ExitIcon());

    // Exactly as wide as the icon.
    setMaxWidth(AppConfig.MENU_WIDTH);
    setMinWidth(AppConfig.MENU_WIDTH);
    // As tall as the whole window; the StackPane stretches the menu up to this height.
    setMaxHeight(AppConfig.WINDOW_HEIGHT);
    setStyle(AppConfig.MENU_STYLE);
  }
}
