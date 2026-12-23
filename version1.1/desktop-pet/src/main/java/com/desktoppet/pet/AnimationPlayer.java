package com.desktoppet.pet;

import com.desktoppet.AppConfig;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.ImageView;

final class AnimationPlayer 
{
    private final ImageView target;

    private Timeline timeline;
    private Animation current;
    private boolean looping;
    private int frameIndex;

    AnimationPlayer(ImageView target)
    {
        this.target = target;
    }

    void loop(Animation animation)
    {
        if (looping && animation == current)
        {
            return;
        }
        else
        {
            start(animation, true, null);
        }
    }

    void playOnce(Animation animation, Runnable onFinished)
    {
        start(animation, false, onFinished);
    }

    void stop()
    {
        if (timeline != null)
        {
            timeline.stop();
            timeline = null;
        }
    }

    private void start(Animation animation, boolean loop, Runnable onFinished)
    {
        stop();

        current = animation;
        looping = loop;
        frameIndex = 0;
        target.setImage(animation.frame(0));

        int cycles = loop ? Timeline.INDEFINITE : animation.size();
        timeline = new Timeline(new KeyFrame(AppConfig.FRAME_DURATION, e -> nextFrame()));
        timeline.setCycleCount(cycles);
        if (onFinished != null)
        {
            timeline.setOnFinished(e -> onFinished.run());
        }

        timeline.play();
    }

    private void nextFrame()
    {
        frameIndex ++;

        if (frameIndex < current.size())
        {
            target.setImage(current.frame(frameIndex));
        }
        else if (looping)
        {
            frameIndex = 0;
            target.setImage(current.frame(0));
        }
    }
}
