package com.desktoppet.pet;

public enum PetState {
    IDLE("idle0", "rest"),
    HOVER("hover", "rest"),
    CALL("call0", "restCall"),
    PET("pet0", "restPet");

    private final String dayFolder;
    private final String nightFolder;

    PetState(String dayFolder, String nightFolder)
    {
        this.dayFolder = dayFolder;
        this.nightFolder = nightFolder;
    }

    public String folder(TimeOfDay time)
    {
        return time == TimeOfDay.DAY ? dayFolder : nightFolder;
    }
}
