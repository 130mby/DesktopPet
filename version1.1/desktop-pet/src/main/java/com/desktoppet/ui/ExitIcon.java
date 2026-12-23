package com.desktoppet.ui;

import com.desktoppet.Resources;
import javafx.application.Platform;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;

final class ExitIcon extends ImageView {

    private static final double PRESSED_OPACITY = 0.8;

    ExitIcon()
    {
        super(Resources.image("/icon/exitIcon.png"));

        setOnMousePressed(e -> setOpacity(PRESSED_OPACITY));
        setOnMouseReleased(e -> setOpacity(1.0));

        setOnMouseClicked(e -> Platform.exit());

        Tooltip.install(this, new Tooltip("Exit App"));
    }
}
