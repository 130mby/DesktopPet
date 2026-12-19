package com.desktoppet;

import java.net.URL;
import javafx.scene.image.Image;

/**
 * Helpers for loading resources (images) stored under {@code src/main/resources}.
 *
 * <p><b>Why not {@code new File("../src/...")} like version1?</b><br>
 * A relative {@code File} path depends on "the folder you were standing in when you ran the
 * command". Run from the wrong place and the images are not found; package the app as a .jar
 * and it breaks completely.
 *
 * <p>{@code getResource("/chara/tara/...")} instead searches the <b>classpath</b> (the list of
 * places where Java looks for classes and resources). Maven puts everything under
 * {@code resources/} on the classpath, so the app works from any folder, and when packaged the
 * images live inside the .jar. The leading {@code /} means "relative to the classpath root".
 */
public final class Resources {

  private Resources() {}

  /** Returns true if the resource exists. */
  public static boolean exists(String path) {
    return Resources.class.getResource(path) != null;
  }

  /**
   * Loads an image from the classpath.
   *
   * @throws IllegalStateException if the image is missing; the message names the exact PATH.
   *     (In version1 a missing image just made the character disappear silently, which is very
   *     hard to debug.)
   */
  public static Image image(String path) {
    URL url = Resources.class.getResource(path);
    if (url == null) {
      throw new IllegalStateException("Resource not found: " + path);
    }
    // Image needs a URL string (file:/... or jar:file:/... once packaged).
    return new Image(url.toExternalForm());
  }
}
