package com.desktoppet.pet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.desktoppet.AppConfig;
import com.desktoppet.Resources;
import org.junit.jupiter.api.Test;

public class PetStateTest
{
    @Test
    void dayAndNightFoldersMatchTheArtwork()
    {
        assertEquals("idle0", PetState.IDLE.folder(TimeOfDay.DAY));
        assertEquals("rest", PetState.IDLE.folder(TimeOfDay.NIGHT));
        assertEquals("call0", PetState.CALL.folder(TimeOfDay.DAY));
        assertEquals("restCall", PetState.CALL.folder(TimeOfDay.NIGHT));
    }

    @Test
    void everyStateHasArtworkForDefaultCharacter()
    {
        for (PetState state : PetState.values())
        {
            for (TimeOfDay time : TimeOfDay.values())
            {
                String path = Animation.framePath(AppConfig.DEFAULT_CHARACTER, state.folder(time), 0);
                assertTrue(Resources.exists(path), "Missing image: " + path);
            }
        }
    }
}
