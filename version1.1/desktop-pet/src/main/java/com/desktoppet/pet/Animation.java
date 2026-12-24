package com.desktoppet.pet;

import com.desktoppet.Resources;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.image.Image;

public record Animation(String name, List<Image> frames)
{
    public Animation
    {
        if (frames.isEmpty())
        {
            throw new IllegalStateException("Animation '" + name + "' has no frame.");
        }
        
        frames = List.copyOf(frames);
    }

    public int size()
    {
        return frames.size();
    }

    public Image frame(int index)
    {
        return frames.get(index);
    }

    public static String framePath(String character, String folder, int index)
    {
        return "/chara/" + character + "/" + folder + "/" + index + ".png";
    }

    public static Animation load(String character, String folder)
    {
        List<Image> frames = new ArrayList<>();

        for (int i = 0; Resources.exists(framePath(character, folder, i)); i ++)
        {
            frames.add(Resources.image(framePath(character, folder, i)));
        }

        return new Animation(folder, frames);
    }
}
