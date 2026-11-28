public class PrototypeRegression {
    private static int checks;
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) {
        Alien prototype = new Alien(150, 25);
        Alien first = prototype.copyAt(168, 43);
        Alien second = prototype.copyAt(186, 61);
        check(first != second && first != prototype && second != prototype, "unique aliens");
        check(first.getBomb() != second.getBomb() && first.getBomb() != prototype.getBomb() && second.getBomb() != prototype.getBomb(), "unique bombs");
        check(first.getImage() == prototype.getImage() && second.getImage() == prototype.getImage(), "shared alien image");
        check(first.getBomb().getImage() == prototype.getBomb().getImage() && second.getBomb().getImage() == prototype.getBomb().getImage(), "shared bomb image");
        first.act(10);
        first.die();
        first.setDying(true);
        first.getBomb().setDestroyed(false);
        first.getBomb().setX(200);
        first.getBomb().setY(70);
        first.setImage(null);
        check(prototype.getX() == 150 && prototype.getY() == 25 && prototype.isVisible() && !prototype.isDying(), "template unaffected");
        check(second.getX() == 186 && second.getY() == 61 && second.isVisible() && !second.isDying(), "sibling unaffected");
        check(prototype.getBomb().isDestroyed() && prototype.getBomb().getX() == 150 && prototype.getBomb().getY() == 25, "template bomb unaffected");
        check(second.getBomb().isDestroyed() && second.getBomb().getX() == 186 && second.getBomb().getY() == 61, "sibling bomb unaffected");
        check(prototype.getImage() != null && second.getImage() != null, "image field replacement independent");
        Alien copied = first.copyAt(300, 100);
        check(copied.getX() == 300 && copied.getY() == 100, "copy relocation");
        check(!copied.isVisible() && copied.isDying() && copied.getImage() == null, "copied sprite state");
        check(copied.getBomb().getX() == 322 && copied.getBomb().getY() == 127, "relative bomb location");
        check(!copied.getBomb().isDestroyed(), "copied bomb state");
        copied.getBomb().setDestroyed(true);
        check(!first.getBomb().isDestroyed(), "copy's bomb state independent");
        System.out.println("Prototype assertions passed: " + checks);
    }
}
