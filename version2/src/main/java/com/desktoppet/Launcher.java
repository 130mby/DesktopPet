package com.desktoppet;

import javafx.application.Application;

/**
 * A "safe" entry point for the .jar.
 *
 * <p><b>Why a separate class?</b><br>
 * If the class holding {@code main} also extends {@code Application} (like
 * {@link DesktopPetApp}), running from a normal .jar makes Java check for JavaFX modules first
 * and fail with <i>"JavaFX runtime components are missing"</i>. Putting {@code main} in a class
 * that does NOT extend Application avoids that error. (Version1 did this correctly too.)
 */
public final class Launcher {

  private Launcher() {}

  public static void main(String[] args) {
    // launch() starts JavaFX and then calls DesktopPetApp.start(...) for us.
    Application.launch(DesktopPetApp.class, args);
  }
}
