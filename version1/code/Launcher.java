/* App Launcher */

/*
 * EXPLANATION (added for learning; behaviour unchanged):
 *
 * This class has a single job: forward to DesktopPet.main.
 *
 * WHY NOT RUN DesktopPet DIRECTLY?
 *   DesktopPet extends javafx.application.Application. When packaged as a .jar, a main class
 *   that extends Application often fails with "JavaFX runtime components are missing".
 *   Putting main in a class that does NOT extend Application (like this one) is the standard
 *   trick to avoid that error.  => This is something version 1 does RIGHT.
 */
public class Launcher
{
  // main: where Java starts running the program. "String[] args" are the command-line arguments.
  public static void main(String[] args)
  {
    DesktopPet.main(args);
  }
}
