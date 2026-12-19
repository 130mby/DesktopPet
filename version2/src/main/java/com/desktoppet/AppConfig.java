package com.desktoppet;

import javafx.util.Duration;

/**
 * The single place that holds the application's configuration numbers.
 *
 * <p><b>Why does this file exist?</b><br>
 * In version1, numbers such as {@code 125}, {@code 250}, {@code 40} and {@code 19} were
 * scattered through the code (these are called <i>magic numbers</i>: reading the code does not
 * tell you what they mean). Collecting them in one place with clear names means:
 * <ul>
 *   <li>The code is self-explanatory ({@code FRAME_DURATION} is clearer than {@code 125}).</li>
 *   <li>To tweak something (e.g. make the character animate faster) you change ONE place.</li>
 * </ul>
 *
 * <p><b>Java concepts in this file:</b>
 * <ul>
 *   <li>{@code final class}: a class nobody can extend.</li>
 *   <li>{@code private AppConfig()}: a private constructor so nobody can {@code new AppConfig()}.
 *       This class is only a "cabinet of constants"; it never needs instances.</li>
 *   <li>{@code static final}: a constant - it belongs to the class (not to each object) and can
 *       never be reassigned. Naming convention: UPPER_SNAKE_CASE.</li>
 * </ul>
 */
public final class AppConfig {

  /** Default character = the folder name under resources/chara/. */
  public static final String DEFAULT_CHARACTER = "tara";

  /** Window size (exactly the size of one 250x150 image frame). */
  public static final double WINDOW_WIDTH = 250;
  public static final double WINDOW_HEIGHT = 150;

  /** Distance, in pixels, between the window and the right/bottom screen edge. */
  public static final double SCREEN_MARGIN = 20;

  /** Radius (pixels) of the centre circle the mouse must touch to "interact" with the character. */
  public static final double HIT_RADIUS = 40;

  /** How long each frame is shown. 125ms = 8 frames per second. */
  public static final Duration FRAME_DURATION = Duration.millis(125);

  /** From this hour (24h clock) the character switches to night mode (goes to sleep). */
  public static final int NIGHT_START_HOUR = 19;

  /** How often the app re-checks whether it is now day or night (version1 checked only once). */
  public static final Duration CLOCK_CHECK_INTERVAL = Duration.minutes(1);

  /** Width of the left-hand menu (the same as the 25px icon). */
  public static final double MENU_WIDTH = 25;

  /** Menu background: grey, slightly transparent (0.8). */
  public static final String MENU_STYLE = "-fx-background-color: rgba(128, 128, 128, 0.8);";

  private AppConfig() {
    // Intentionally empty: prevents creating instances.
  }
}
