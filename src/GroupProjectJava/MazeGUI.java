package GroupProjectJava;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import javax.swing.*;

/**
 * The main window for the maze game, built with Swing.
 * <p>
 * The window has a <b>Game</b> menu for opening a level file and resetting the
 * current level, an information bar that shows the step and coin counts, and a
 * panel that draws the maze. The arrow keys move the player. Each time the
 * player moves, the enemy gets a turn to run away. When the player reaches the
 * exit, a message shows the final score: {@code (steps * -1) + (coins * 5)}.
 * <p>
 * Tile colors: light gray is floor, dark gray is wall, yellow is a coin,
 * magenta is the exit, blue is the player and green is the enemy.
 */
public class MazeGUI extends JFrame {
	/** The level as loaded from the file, used for resetting. */
	private Board originalBoard;
	/** The board being played and drawn. */
	private Board currentBoard;
	/** Tracks which coins have not been collected yet. */
	private Board coinBoard;
	/** Game rules for the current level; {@code null} when no game is running. */
	private GameEngine engine;
	/** Panel that draws the maze. */
	private GamePanel gamePanel;
	/** Panel that shows the step and coin counts. */
	private InfoPanel infoPanel;
	/** The Game &gt; Reset menu item. */
	private JMenuItem resetItem;
	/** Number of steps taken in the current game. */
	private int stepCounter;

	/**
	 * Creates the game window, its menu, the information bar and the maze panel,
	 * and sets up the arrow-key controls. No level is loaded until the player
	 * chooses <b>Game &gt; Open</b>.
	 */
	public MazeGUI() {
		setTitle("16-Bit Maze");
		setSize(640, 480); // Adjusted for 10x5 grid with scaling
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		initMenu();

		infoPanel = new InfoPanel();
		gamePanel = new GamePanel();
		add(infoPanel, BorderLayout.NORTH);
		add(gamePanel, BorderLayout.CENTER);

		// Handle Keyboard Input
		addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (engine == null)
					return;

				boolean moved = false;

				switch (e.getKeyCode()) {
					case KeyEvent.VK_UP -> moved = engine.movePlayer(-1, 0);
					case KeyEvent.VK_DOWN -> moved = engine.movePlayer(1, 0);
					case KeyEvent.VK_LEFT -> moved =engine.movePlayer(0, -1);
					case KeyEvent.VK_RIGHT -> moved = engine.movePlayer(0, 1);
				}

				if(moved){
					infoPanel.setInfoSteps(++stepCounter);
					engine.moveEnemy();
				}
				boolean playerOnCoin = engine.playerOnCoin(coinBoard);

				//System.out.println("Player on coin: " + playerOnCoin);
				
				if(playerOnCoin){
					infoPanel.setInfoCoins(infoPanel.getInfoCoins() + 1);
				}

				gamePanel.repaint();


				// Check for victory
				if (engine.playerWins()) {
					JOptionPane.showMessageDialog(MazeGUI.this,
							"Congratulations! You found the exit.\nYour got "
									+ ((infoPanel.getInfoSteps() * -1) + (infoPanel.getInfoCoins() * 5))
									+ "points",
							"Level Complete", JOptionPane.INFORMATION_MESSAGE);

					// Optional: Disable engine to prevent movement after win
					engine = null;
					resetItem.setEnabled(true); // Enable reset after winning
				}
			}
		});
	}

	/** Builds the Game menu with its Open and Reset items. */
	private void initMenu() {
		JMenuBar menuBar = new JMenuBar();
		JMenu gameMenu = new JMenu("Game");

		JMenuItem openItem = new JMenuItem("Open");
		resetItem = new JMenuItem("Reset");
		resetItem.setEnabled(false); // Disabled by default

		openItem.addActionListener(e -> openFile());
		resetItem.addActionListener(e -> resetGame());

		gameMenu.add(openItem);
		gameMenu.add(resetItem);
		menuBar.add(gameMenu);
		setJMenuBar(menuBar);
	}

	/**
	 * Shows a file chooser and loads the selected CSV level. Keeps an untouched
	 * copy of the level for resetting, a copy to play on, and a copy for tracking
	 * coins.
	 */
	private void openFile() {
		JFileChooser fileChooser = new JFileChooser(System.getProperty("user.dir"));
		int result = fileChooser.showOpenDialog(this);

		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			CSVBoardLoader loader = new CSVBoardLoader();

			// Load and Store
			originalBoard = loader.load(selectedFile.getAbsolutePath());
			currentBoard = originalBoard.clone();
			coinBoard = originalBoard.clone();
			engine = new GameEngine(currentBoard);

			resetItem.setEnabled(true);
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
		}
	}

	/**
	 * Restarts the current level from its original layout and sets the step and
	 * coin counts back to zero.
	 */
	private void resetGame() {
		if (originalBoard != null) {
			currentBoard = originalBoard.clone();
			coinBoard = originalBoard.clone();
			stepCounter = 0;
			infoPanel.setInfoSteps(stepCounter);
			infoPanel.setInfoCoins(0);
			engine = new GameEngine(currentBoard);
			gamePanel.setBoard(currentBoard);
			gamePanel.repaint();
		}
	}

	/** Panel at the top of the window that shows the step and coin counts. */
	private class InfoPanel extends JPanel {
		private JLabel infoSteps;
		private JLabel infoCoins;

		/** Creates the panel with both counts starting at 0. */
		public InfoPanel() {
			this.setLayout(new FlowLayout());
			this.add(new JLabel("Steps: "));
			// infoRemainingSteps is a label which value can be changed using its method
			// called
			// setText
			infoSteps = new JLabel("0");
			this.add(infoSteps);
			this.add(new JLabel("Coins: "));
			// infoCoins is a label which value can be changed using its method called
			// setText
			infoCoins = new JLabel("0");
			this.add(infoCoins);
		}

		/**
		 * Updates the step count shown on screen.
		 *
		 * @param remainingSteps the step count to show
		 */
		public void setInfoSteps(int remainingSteps) {
			this.infoSteps.setText(Integer.toString(remainingSteps));
		}

		/**
		 * Returns the step count shown on screen.
		 *
		 * @return the current step count
		 */
		public int getInfoSteps() {
			return Integer.parseInt(this.infoSteps.getText());
		}

		/**
		 * Updates the coin count shown on screen.
		 *
		 * @param infoCoins the coin count to show
		 */
		public void setInfoCoins(int infoCoins) {
			this.infoCoins.setText(Integer.toString(infoCoins));
		}

		/**
		 * Returns the coin count shown on screen.
		 *
		 * @return the current coin count
		 */
		public int getInfoCoins() {
			return Integer.parseInt(this.infoCoins.getText());
		}
	}

	/** Panel that draws the maze as a grid of colored 64-pixel tiles. */
	private class GamePanel extends JPanel {
		private Board board;
		private final int TILE_SIZE = 64; // Scale up for visibility

		/**
		 * Sets which board this panel draws.
		 *
		 * @param board the board to draw
		 */
		public void setBoard(Board board) {
			this.board = board;
		}

		/**
		 * Draws every cell of the board. Draws nothing if no level is loaded.
		 *
		 * @param g the graphics context to draw with
		 */
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (board == null)
				return;

			for (int r = 0; r < 6; r++) {
				for (int c = 0; c < 10; c++) {
					int cell = board.getCell(r, c);
					drawTile(g, cell, c * TILE_SIZE, r * TILE_SIZE);
				}
			}
		}

		/**
		 * Draws one tile in the color for its cell code, with a white outline.
		 *
		 * @param g    the graphics context to draw with
		 * @param type the cell code
		 * @param x    the left edge of the tile, in pixels
		 * @param y    the top edge of the tile, in pixels
		 */
		private void drawTile(Graphics g, int type, int x, int y) {
			// Placeholder colors until you link the sprite loading logic
			switch (type) {
				case 0 -> g.setColor(Color.LIGHT_GRAY); // Floor
				case 1 -> g.setColor(Color.DARK_GRAY); // Wall
				case 2 -> g.setColor(Color.YELLOW); // Coin
				case 5 -> g.setColor(Color.MAGENTA); // Exit
				case 6 -> g.setColor(Color.BLUE); // Player
				case 7 -> g.setColor(Color.GREEN); // Enemy
				default -> g.setColor(Color.BLACK);
			}
			g.fillRect(x, y, TILE_SIZE, TILE_SIZE);
			g.setColor(Color.WHITE);
			g.drawRect(x, y, TILE_SIZE, TILE_SIZE); // Grid lines
		}
	}

	/**
	 * Starts the game by opening the main window.
	 *
	 * @param args command-line arguments (not used)
	 */
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new MazeGUI().setVisible(true));
	}
}
