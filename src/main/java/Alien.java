import javax.swing.ImageIcon;

/**
 * 
 * @author 
 */
public class Alien extends Sprite {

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

    /*
     * Getters & Setters
     */
    
	public Bomb getBomb() {
		return bomb;
	}

}