package com.desktoppet.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

/**
 * Unit test: automatically checks one small piece of logic. Run with {@code mvn test}.
 *
 * <p><b>Why test?</b> After changing code, running the tests tells you immediately whether you
 * broke something that used to work, without opening the app and clicking around. A test's name
 * should describe what we expect.
 */
class TimeOfDayTest {

  @Test
  void morningIsDay() {
    assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(9, 0)));
  }

  @Test
  void justBeforeNightStartsIsStillDay() {
    assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(18, 59)));
  }

  @Test
  void nightStartsAtSevenPm() {
    assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(LocalTime.of(19, 0)));
  }

  @Test
  void lateEveningIsNight() {
    assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(LocalTime.of(23, 30)));
  }

  /** Records the current behaviour (same as version1): after midnight is still "day". If the rule changes later, update this test. */
  @Test
  void afterMidnightIsDayInCurrentRules() {
    assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(2, 0)));
  }
}
