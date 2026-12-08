import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

import javax.swing.ImageIcon;
import javax.swing.JPanel;
import javax.imageio.ImageIO;

/**
 * 
 * @author
 */
public class Board extends JPanel implements Runnable, Commons {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private Dimension d;
	private ArrayList<Alien> aliens;
	private FormationMember formation;
	private Player player;
	private Shot shot;
	private final GameResultFacade resultScreen = new GameResultFacade();

	private int alienX = 150;
	private int alienY = 25;
	private int direction = -1;
	private int deaths = 0;

	private volatile GameState state = new PlayingState();
	private final InputHandler input = new InputHandler();
	private final String expl = "/img/explosion.png";

	private Thread animator;

	/*
	 * Constructor
	 */
	public Board() {
		addKeyListener(input);
		setFocusable(true);
		d = new Dimension(BOARD_WIDTH, BOARD_HEIGTH);
		setBackground(Color.black);

		gameInit();
		setDoubleBuffered(true);
	}

	public void addNotify() {
		super.addNotify();
		gameInit();
	}

	public void gameInit() {
		aliens = new ArrayList<Alien>();

		Alien prototype = new Alien(alienX, alienY);

		for (int i = 0; i < 4; i++) {
			for (int j = 0; j < 6; j++) {
				aliens.add(prototype.copyAt(alienX + 18 * j, alienY + 18 * i));
			}
		}

		formation = new AlienFormation(aliens);

		player = new Player();
		shot = new Shot();
		bindKeys();

		if (animator == null || !state.isRunning()) {
			animator = new Thread(this);
			animator.start();
		}
	}

	public void drawAliens(Graphics g) {
		Iterator it = aliens.iterator();

		while (it.hasNext()) {
			Alien alien = (Alien) it.next();

			if (alien.isVisible()) {
				g.drawImage(alien.getImage(), alien.getX(), alien.getY(), this);
			}

			if (alien.isDying()) {
				alien.die();
			}
		}
	}

	public void drawPlayer(Graphics g) {
		if (player.isVisible()) {
			g.drawImage(player.getImage(), player.getX(), player.getY(), this);
		}

		if (player.isDying()) {
			player.die();
			setState(new DefeatState("Seu planeta nos pertence agora..."));
		}
	}

	public void drawGameEnd(Graphics g) {
		resultScreen.drawGameEnd(g, this);
	}

	public void drawShot(Graphics g) {
		if (shot.isVisible())
			g.drawImage(shot.getImage(), shot.getX(), shot.getY(), this);
	}

	public void drawBombing(Graphics g) {
		Iterator i3 = aliens.iterator();

		while (i3.hasNext()) {
			Alien a = (Alien) i3.next();

			Bomb b = a.getBomb();

			if (!b.isDestroyed()) {
				g.drawImage(b.getImage(), b.getX(), b.getY(), this);
			}
		}
	}

	public void paint(Graphics g) {
		super.paint(g);

		g.setColor(Color.black);
		g.fillRect(0, 0, d.width, d.height);
		g.setColor(Color.green);

		state.render(this, g);

		Toolkit.getDefaultToolkit().sync();
		g.dispose();
	}

	public void gameOver() {
		state.showResult(resultScreen, getGraphics(), this);
	}

	public void animationCycle() {
		if (deaths == NUMBER_OF_ALIENS_TO_DESTROY) {
			setState(new VictoryState("Parabéns! Você salvou a galáxia!"));
		}

		// player

		player.act();

		// shot
		if (shot.isVisible()) {
			Iterator it = aliens.iterator();
			int shotX = shot.getX();
			int shotY = shot.getY();

			while (it.hasNext()) {
				Alien alien = (Alien) it.next();
				int alienX = alien.getX();
				int alienY = alien.getY();

				if (alien.isVisible() && shot.isVisible()) {
					if (shotX >= (alienX) && shotX <= (alienX + ALIEN_WIDTH)
							&& shotY >= (alienY)
							&& shotY <= (alienY + ALIEN_HEIGHT)) {
						ImageIcon ii = new ImageIcon(getClass().getResource(
								expl));
						alien.setImage(ii.getImage());
						alien.setDying(true);
						deaths++;
						shot.die();
					}
				}
			}

			int y = shot.getY();
			y -= 8;
			if (y < 0)
				shot.die();
			else
				shot.setY(y);
		}

		// aliens

		Iterator it1 = aliens.iterator();

		while (it1.hasNext()) {
			Alien a1 = (Alien) it1.next();
			int x = a1.getX();

			if (x >= BOARD_WIDTH - BORDER_RIGHT && direction != -1) {
				direction = -1;
				formation.moveDown(GO_DOWN);
			}

			if (x <= BORDER_LEFT && direction != 1) {
				direction = 1;

				formation.moveDown(GO_DOWN);
			}
		}

		if (formation.hasReachedGround(GROUND - ALIEN_HEIGHT)) {
			setState(new DefeatState("Aliens estão invadindo a galáxia!"));
		}
		formation.moveHorizontally(direction);

		// bombs

		Iterator i3 = aliens.iterator();
		Random generator = new Random();

		while (i3.hasNext()) {
			int shot = generator.nextInt(15);
			Alien a = (Alien) i3.next();
			Bomb b = a.getBomb();
			if (shot == CHANCE && a.isVisible() && b.isDestroyed()) {

				b.setDestroyed(false);
				b.setX(a.getX());
				b.setY(a.getY());
			}

			int bombX = b.getX();
			int bombY = b.getY();
			int playerX = player.getX();
			int playerY = player.getY();

			if (player.isVisible() && !b.isDestroyed()) {
				if (bombX >= (playerX) && bombX <= (playerX + PLAYER_WIDTH)
						&& bombY >= (playerY)
						&& bombY <= (playerY + PLAYER_HEIGHT)) {
					ImageIcon ii = new ImageIcon(this.getClass().getResource(
							expl));
					player.setImage(ii.getImage());
					player.setDying(true);
					b.setDestroyed(true);
					;
				}
			}

			if (!b.isDestroyed()) {
				b.setY(b.getY() + 1);
				if (b.getY() >= GROUND - BOMB_HEIGHT) {
					b.setDestroyed(true);
				}
			}
		}
	}

	public void run() {
		long beforeTime, timeDiff, sleep;

		beforeTime = System.currentTimeMillis();

		while (state.isRunning()) {
			repaint();
			animationCycle();

			timeDiff = System.currentTimeMillis() - beforeTime;
			sleep = DELAY - timeDiff;

			if (sleep < 0)
				sleep = 1;
			try {
				Thread.sleep(sleep);
			} catch (InterruptedException e) {
				System.out.println("interrupted");
			}
			beforeTime = System.currentTimeMillis();
		}
		gameOver();
	}

	/*
	 * The movement commands keep a reference to the current Player, so the
	 * bindings are rebuilt every time gameInit() replaces it.
	 */
	private void bindKeys() {
		Command stop = new MoveCommand(player, 0);
		input.bind(KeyEvent.VK_LEFT, new MoveCommand(player, -Player.SPEED), stop);
		input.bind(KeyEvent.VK_RIGHT, new MoveCommand(player, Player.SPEED), stop);
		input.bind(KeyEvent.VK_SPACE, new FireCommand(this), null);
	}

	/*
	 * Receiver action of FireCommand: one shot at a time, and only while the
	 * game is running.
	 */
	void fire() {
		if (state.isRunning() && !shot.isVisible()) {
			shot = new Shot(player.getX(), player.getY());
		}
	}

	void setState(GameState next) {
		state = next;
	}
}