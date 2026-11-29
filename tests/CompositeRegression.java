import java.util.Arrays;
import java.util.Collections;

/** Checks the uniform component contract, including a group containing another group. */
public class CompositeRegression {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) {
        Alien first = new Alien(10, 20);
        Alien second = new Alien(30, 40);
        second.die();
        FormationMember inner = new AlienFormation(Arrays.asList(first, second));
        Alien third = new Alien(50, 60);
        FormationMember outer = new AlienFormation(Arrays.asList(inner, third));
        outer.moveHorizontally(3);
        check(first.getX()==13 && third.getX()==53, "visible nested members move");
        check(second.getX()==30, "invisible member does not move horizontally");
        outer.moveDown(5);
        check(first.getY()==25 && second.getY()==45 && third.getY()==65, "all members descend");
        check(outer.hasReachedGround(64), "ground query propagated");
        check(!outer.hasReachedGround(65), "strict ground threshold");
        second.setY(999);
        check(!outer.hasReachedGround(65), "invisible member ignored");
        FormationMember empty = new AlienFormation(Collections.emptyList());
        empty.moveHorizontally(1);
        empty.moveDown(10);
        check(!empty.hasReachedGround(0), "empty group");
        System.out.println("Composite assertions passed: " + checks);
    }
}
