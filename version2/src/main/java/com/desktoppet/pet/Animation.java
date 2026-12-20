package com.desktoppet.pet;

import com.desktoppet.Resources;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;

/**
 * One animation = a list of frame images that are ALREADY LOADED into memory.
 *
 * <p><b>Why this matters (version1's two biggest problems):</b>
 * <ol>
 *   <li><b>Loading images from disk on every frame.</b> Version1 called {@code new Image(file)}
 *       8 times per second on the UI thread, which is wasteful and can stutter. Here images are
 *       loaded ONCE and then simply reused.</li>
 *   <li><b>Hard-coded frame counts</b> ({@code % 9}, {@code % 8}...). Adding or removing an image
 *       and forgetting to update the number breaks the animation. Here we <i>count
 *       automatically</i>: as long as {@code 0.png, 1.png, 2.png...} exist, we load them until
 *       the files run out.</li>
 * </ol>
 *
 * <p>A <b>{@code record}</b> (Java 16+) is a quick way to declare a class that only holds
 * immutable data. Java generates the constructor, the accessors {@code name()} and
 * {@code frames()}, {@code equals} and {@code toString} for you.
 *
 * @param name   the folder name (to make logs and error messages easier to understand)
 * @param frames the frame images, in order
 */
public record Animation(String name, List<Image> frames) {

  /**
   * "Compact constructor": runs to validate the data every time an Animation is created.
   * <i>Fail fast</i> principle: report problems immediately instead of continuing with broken data.
   */
  public Animation {
    if (frames.isEmpty()) {
      throw new IllegalStateException("Animation '" + name + "' has no frames");
    }
    // Copy into an unmodifiable list => nobody can accidentally corrupt the animation from outside.
    frames = List.copyOf(frames);
  }

  /** Number of frames. */
  public int size() {
    return frames.size();
  }

  /** Gets frame number {@code index} (starting from 0). */
  public Image frame(int index) {
    return frames.get(index);
  }

  /** Resource path of one frame, e.g. {@code /chara/tara/idle0/3.png}. */
  public static String framePath(String character, String folder, int index) {
    return "/chara/" + character + "/" + folder + "/" + index + ".png";
  }

  /**
   * Loads every frame of a folder: 0.png, 1.png, ... until the next file does not exist.
   *
   * @throws IllegalStateException if the folder contains no images
   */
  public static Animation load(String character, String folder) {
    List<Image> frames = new ArrayList<>();
    // The loop's stop condition lives in the header: it ends when the next frame file is missing.
    for (int i = 0; Resources.exists(framePath(character, folder, i)); i++) {
      frames.add(Resources.image(framePath(character, folder, i)));
    }
    return new Animation(folder, frames);
  }
}
