package com.desktoppet;

import javafx.util.Duration;

public final class AppConfig
{
    public static final String DEFAULT_CHARACTER = "tara";

    public static final double WINDOW_WIDTH = 250;
    public static final double WINDOW_HEIGHT = 150;

    public static final double SCREEN_MARGIN = 20;

    public static final double HIT_RADIUS = 40;

    public static final Duration FRAME_DURATION = Duration.millis(125);

    public static final int DAY_START_HOUR = 9;
    public static final int NIGHT_START_HOUR = 19;
    
    public static final Duration CLOCK_CHECK_INTERVAL = Duration.minutes(1);

    public static final double MENU_WIDTH = 25;

    public static final String MENU_STYLE = "-fx-background-color: rgba(128, 128, 128, 0.8);";

    private AppConfig() {}
}
