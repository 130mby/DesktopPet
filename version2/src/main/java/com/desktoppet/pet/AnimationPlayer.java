package com.desktoppet.pet;

import com.desktoppet.AppConfig;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.image.ImageView;

/**
 * An animation "player": swaps the image on an {@link ImageView} at a steady rhythm.
 *
 * <p><b>Why is it separate from PetView?</b> Version1 mixed "running the animation" and "handling
 * the mouse" in one 200-line class. Here AnimationPlayer only knows how to <i>play an Animation,
 * looping or once</i>. It knows nothing about the mouse, the menu or day/night. Small classes with
 * one job => easy to understand and easy to change.
 *
 * <p><b>About {@link Timeline}:</b> a JavaFX timer that, every {@code FRAME_DURATION}, runs a piece
 * of code on the UI thread (so it is safe to change images, with no threading worries).
 */
final class AnimationPlayer {

  private final ImageView target;

  private Timeline timeline;
  private Animation current;
  private boolean looping;
  private int frameIndex;

  AnimationPlayer(ImageView target) {
    this.target = target;
  }

  /** Plays in a loop. If this exact animation is already looping, leave it alone (no restart). */
  void loop(Animation animation) {
    if (looping && animation == current) {
      return; // avoids flicker when the mouse enters/leaves repeatedly but the animation is unchanged
    }
    start(animation, true, null);
  }

  /**
   * Plays exactly once (each frame shown one time), then calls {@code onFinished}.
   *
   * <p>{@code Runnable} is "a piece of code to run later" (usually passed as a lambda
   * {@code () -> ...}).
   */
  void playOnce(Animation animation, Runnable onFinished) {
    start(animation, false, onFinished);
  }

  /** Stops completely (used when the application closes). */
  void stop() {
    if (timeline != null) {
      timeline.stop();
      timeline = null;
    }
  }

  private void start(Animation animation, boolean loop, Runnable onFinished) {
    stop(); // always stop the old animation first, so two Timelines never swap images at once

    current = animation;
    looping = loop;
    frameIndex = 0;
    target.setImage(animation.frame(0)); // show the first frame IMMEDIATELY, don't wait 125ms

    // Looping: run forever (INDEFINITE). Play once: as many ticks as frames (the last tick lets
    // the final frame stay visible for its full duration before reporting "finished").
    int cycles = loop ? Timeline.INDEFINITE : animation.size();
    timeline = new Timeline(new KeyFrame(AppConfig.FRAME_DURATION, e -> nextFrame()));
    timeline.setCycleCount(cycles);
    if (onFinished != null) {
      timeline.setOnFinished(e -> onFinished.run());
    }
    timeline.play();
  }

  /** Advances to the next frame. */
  private void nextFrame() {
    frameIndex++;
    if (frameIndex < current.size()) {
      target.setImage(current.frame(frameIndex));
    } else if (looping) {
      frameIndex = 0; // end of the cycle -> back to the first frame
      target.setImage(current.frame(0));
    }
    // Playing once and out of frames: do nothing, keep the last frame until onFinished runs.
  }
}
