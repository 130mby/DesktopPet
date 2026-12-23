package com.desktoppet.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalTime;
import org.junit.jupiter.api.Test;

public class TimeOfDayTest
{
    @Test
    void morningIsDay()
    {
        assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(9, 0)));
    }

    @Test
    void justBeforeNightStartsIsStillDay()
    {
        assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(18, 59)));
    }

    @Test
    void nightStartsAtSevenPm()
    {
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(LocalTime.of(19, 0)));
    }
    
    @Test
    void lateEveningIsNight()
    {
        assertEquals(TimeOfDay.NIGHT, TimeOfDay.at(LocalTime.of(23, 30)));
    }

    @Test
    void afterMidnightIsDayInCurrentRules()
    {
        assertEquals(TimeOfDay.DAY, TimeOfDay.at(LocalTime.of(8, 0)));
    }
}
