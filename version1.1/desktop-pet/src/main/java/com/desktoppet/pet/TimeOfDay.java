package com.desktoppet.pet;

import java.time.LocalTime;

public enum TimeOfDay {
    DAY,
    NIGHT;

    public static TimeOfDay at(LocalTime time)
    {
        return (time.getHour() < 19 && time.getHour() > 9) ? DAY : NIGHT;
    }

    public static TimeOfDay now()
    {
        return at(LocalTime.now());
    }
}
