package com.desktoppet.ui;

import com.desktoppet.Resources;
import javafx.application.Platform;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;

/**
 * The exit button: an icon that closes the application when clicked.
 *
 * <p>Unlike version1, the image is loaded with {@link Resources#image(String)}, so it does not
 * depend on the folder you run from.
 */
final class ExitIcon extends ImageView {

  private static final double PRESSED_OPACITY = 0.8;

  ExitIcon() {
    super(Resources.image("/icon/exitIcon.png"));

    // Press effect: fade slightly while the mouse is held, back to normal on release.
    setOnMousePressed(e -> setOpacity(PRESSED_OPACITY));
    setOnMouseReleased(e -> setOpacity(1.0));

    // Platform.exit() shuts JavaFX down politely (it calls stop() so we can clean up),
    // unlike System.exit().
    setOnMouseClicked(e -> Platform.exit());

    // The hint shown when the mouse hovers over the icon.
    Tooltip.install(this, new Tooltip("Exit App"));
  }
}
