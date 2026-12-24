package com.desktoppet;

import java.net.URL;
import javafx.scene.image.Image;

public class Resources
{

    private Resources() {}

    public static boolean exists(String path)
    {
        return Resources.class.getResource(path) != null;
    }

    public static Image image(String path)
    {
        URL url = Resources.class.getResource(path);
        if (url == null)
        {
            throw new IllegalStateException("Resource not found: " + path);
        }

        return new Image(url.toExternalForm());
    }
}
