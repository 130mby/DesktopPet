package com.desktoppet.ui;

import com.desktoppet.AppConfig;

import javafx.scene.layout.VBox;

public final class MenuPane extends VBox
{
    public MenuPane()
    {
        getChildren().addAll(new ExitIcon());

        setMaxWidth(AppConfig.MENU_WIDTH);
        setMinWidth(AppConfig.MENU_WIDTH);

        setMaxHeight(AppConfig.WINDOW_HEIGHT);
        
        setStyle(AppConfig.MENU_STYLE);
    }
}
