package com.desktoppet.pet;

/**
 * The character's states, and the image folder for each state by day and by night.
 *
 * <p><b>Why does this file exist?</b><br>
 * Version1 had 7 {@code EventHandler} fields (idle0, rest, hover, call0, restCall, pet0,
 * restPet) in which "day" and "night" were mixed together, and every place had to write
 * {@code if (clock) ... else ...}. Here we split it into 2 independent dimensions:
 * <ul>
 *   <li><b>State</b> (IDLE, HOVER, CALL, PET): what the character is doing.</li>
 *   <li><b>Time of day</b> ({@link TimeOfDay}): day or night.</li>
 * </ul>
 * A (state, time of day) pair maps to exactly one image folder. Adding a new state = adding one
 * line here.
 *
 * <p>This is an {@code enum} with fields: each value carries 2 strings passed to the constructor.
 */
public enum PetState {
  /** Standing still. At night: sleeping ("rest"). */
  IDLE("idle0", "rest"),
  /** The mouse is over the character. At night it keeps sleeping, so "rest" is reused (like version1). */
  HOVER("hover", "rest"),
  /** Called (clicked). Plays once, then returns. */
  CALL("call0", "restCall"),
  /** Being petted (mouse dragged over the character). */
  PET("pet0", "restPet");

  private final String dayFolder;
  private final String nightFolder;

  PetState(String dayFolder, String nightFolder) {
    this.dayFolder = dayFolder;
    this.nightFolder = nightFolder;
  }

  /** The folder holding this state's images during part of the day {@code time}. */
  public String folder(TimeOfDay time) {
    return time == TimeOfDay.DAY ? dayFolder : nightFolder;
  }
}
