package com.desktoppet.pet;

import com.desktoppet.Resources;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

/**
 * A character's "image store": holds every animation, already loaded.
 *
 * <p><b>Why does this replace version1's {@code TaraPane}?</b><br>
 * {@code TaraPane} was a subclass that only assigned a path string. Characters differ only in
 * <i>data</i> (their image set), not in <i>behaviour</i>, so inheritance is unnecessary. A rule
 * worth remembering: <b>"prefer composition over inheritance"</b>. Adding a new character = adding
 * an image folder {@code resources/chara/<name>/} and passing its name to {@link #load(String)};
 * no new class is needed.
 */
public final class PetSprites {

  private final String character;
  private final Map<String, Animation> byFolder;

  private PetSprites(String character, Map<String, Animation> byFolder) {
    this.character = character;
    this.byFolder = byFolder;
  }

  /**
   * Loads every animation the character {@code character} needs.
   *
   * @throws IllegalStateException if an image folder is missing (the message says which one)
   */
  public static PetSprites load(String character) {
    Map<String, Animation> map = new HashMap<>();
    // Walk every combination (state x time of day). computeIfAbsent: a folder that was already
    // loaded (e.g. "rest" is used for both IDLE and HOVER at night) is not loaded a second time.
    for (PetState state : PetState.values()) {
      for (TimeOfDay time : TimeOfDay.values()) {
        String folder = state.folder(time);
        map.computeIfAbsent(folder, f -> Animation.load(character, f));
      }
    }
    return new PetSprites(character, map);
  }

  /** The animation for a state and part of the day. */
  public Animation get(PetState state, TimeOfDay time) {
    return byFolder.get(state.folder(time));
  }

  /** The window/application icon. */
  public Image icon() {
    return Resources.image("/chara/" + character + "/icon.png");
  }
}
