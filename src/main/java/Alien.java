import javax.swing.ImageIcon;

/**
 * 
 * @author 
 */
public class Alien extends Sprite implements FormationMember {

    private Bomb bomb;
    private final String alien = "/img/alien.png";

    /*
     * Constructor
     */
    public Alien(int x, int y) {
        this.x = x;
        this.y = y;

        bomb = new Bomb(x, y);
        ImageIcon ii = new ImageIcon(this.getClass().getResource(alien));
        setImage(ii.getImage());

    }

    private Alien(Alien source) {
        super(source);
        bomb = new Bomb(source.bomb);
    }

    public Alien copyAt(int x, int y) {
        Alien copy = new Alien(this);
        copy.setX(x);
        copy.setY(y);
        copy.bomb.setX(bomb.getX() + x - this.x);
        copy.bomb.setY(bomb.getY() + y - this.y);
        return copy;
    }

    public void act(int direction) {
        this.x += direction;
    }

    @Override
    public void moveHorizontally(int direction) {
        if (isVisible()) {
            act(direction);
        }
    }

    @Override
    public void moveDown(int distance) {
        setY(getY() + distance);
    }

    @Override
    public boolean hasReachedGround(int limit) {
        return isVisible() && getY() > limit;
    }

    /*
     * Getters & Setters
     */
    
	public Bomb getBomb() {
		return bomb;
	}

}