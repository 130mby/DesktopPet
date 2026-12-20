/* TaraPane */

/*
 * EXPLANATION (added for learning; behaviour unchanged):
 *
 * The concrete character "Tara" = CharacterPane + the path to Tara's image folder.
 *
 * "final": no class may extend TaraPane any further.
 * "extends CharacterPane": inherits all the animation and mouse handling of the parent class.
 *
 * WEAKNESSES (design):
 *  - This class exists only to assign one string, so inheritance is overkill. Characters differ
 *    in DATA (their images), not in BEHAVIOUR, so this should be configuration data
 *    (version 2: PetSprites).
 *  - INITIALISATION-ORDER BUG: super() (the parent constructor) runs FIRST and already starts
 *    playing an animation while url is still "../src/chara/null/". Only AFTERWARDS does the
 *    setUrl line below run. So the very first frame is looked up in a non-existent "null"
 *    folder; later frames are correct.
 *    Lesson: do not do work that depends on subclass data inside the parent constructor.
 */
public final class TaraPane extends CharacterPane
{
  public TaraPane()
  {
    super();
    
    this.setUrl("../src/chara/tara/");
  }
}
