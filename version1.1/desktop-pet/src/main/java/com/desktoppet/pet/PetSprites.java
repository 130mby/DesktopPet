package com.desktoppet.pet;

import com.desktoppet.Resources;
import java.util.HashMap;
import java.util.Map;
import javafx.scene.image.Image;

public final class PetSprites {
    private final String character;
    private final Map<String, Animation> byFolder;

    private PetSprites(String character, Map<String, Animation> byFolder)
    {
        this.character = character;
        this.byFolder = byFolder;
    }

    public static PetSprites load(String character)
    {
        Map<String, Animation> map = new HashMap<>();

        for(PetState state : PetState.values())
        {
            for(TimeOfDay time : TimeOfDay.values())
            {
                String folder = state.folder(time);
                map.computeIfAbsent(folder, f -> Animation.load(character, f));
            }
        }

        return new PetSprites(character, map);
    }

    public Animation get(PetState state, TimeOfDay time)
    {
        return byFolder.get(state.folder(time));
    }

    public Image icon()
    {
        return Resources.image("/chara/" + character + "/icon.png");
    }
}
