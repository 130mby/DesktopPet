package com.desktoppet.pet;

import com.desktoppet.AppConfig;
import java.time.LocalTime;

/**
 * The part of the day: daytime or night.
 *
 * <p><b>Why an {@code enum} instead of version1's {@code boolean clock}?</b><br>
 * An {@code enum} is a type with a fixed set of values. {@code TimeOfDay.NIGHT} explains itself,
 * whereas {@code clock == false} makes you remember "was false night or day?". Adding
 * {@code EVENING} later just means adding one value, and the compiler helps you find every place
 * that needs updating.
 */
public enum TimeOfDay {
  DAY,
  NIGHT;

  /**
   * Determines the part of the day at a given moment.
   *
   * <p><b>Why take a {@code LocalTime} parameter instead of calling {@code LocalTime.now()}?</b><br>
   * So it can be <i>tested</i>: a test passes 18:59 or 19:00 and checks the result, without
   * waiting for the evening. This is a basic technique for testable code: separate the "input
   * data" from the "real clock".
   *
   * <p>Note: this keeps version1's behaviour - before 19:00 is day, from 19:00 is night
   * (so 02:00 in the morning still counts as "day"; see the docs for how to improve it).
   */
  public static TimeOfDay at(LocalTime time) {
    return time.getHour() < AppConfig.NIGHT_START_HOUR ? DAY : NIGHT;
  }

  /** The part of the day according to the system clock right now. */
  public static TimeOfDay now() {
    return at(LocalTime.now());
  }
}
