package GroupProjectJava;

/**
 * Runs the rules of the maze game: moving the player, moving the fleeing
 * enemy, collecting coins, and deciding when the player has won.
 * <p>
 * The player chases an enemy that runs away. While the enemy is still on the
 * board the exit is hidden. Moving the player onto the enemy's cell catches it,
 * which reveals the exit. The player wins by then reaching the exit. If a
 * level has no enemy, the exit is visible from the start.
 */
public class GameEngine {
	private Board board;
	private int playerRow;
	private int playerCol;
	private int enemyRow = -1;
	private int enemyCol = -1;
	private int exitRow;
	private int exitCol;
	private boolean enemyCaught;
	private boolean exitVisible;
	private int cellUnderEnemy = FLOOR; // what the enemy is standing on (floor or coin)

	// Cell Type Constants
	private static final int FLOOR = 0;
	private static final int WALL = 1;
	private static final int COIN = 2;
	private static final int EXIT = 5;
	private static final int PLAYER = 6;
	private static final int ENEMY = 7;

	/**
	 * Creates a game engine for a board. Finds the starting positions of the
	 * player, the exit and the enemy. If the board has an enemy, the exit is
	 * hidden until the enemy is caught.
	 *
	 * @param board the board to play on; the engine changes this board as pieces
	 *              move
	 */
	public GameEngine(Board board) {
		this.board = board;
		findPlayer();
		findExit();
		findEnemy();
		if (enemyRow >= 0 && enemyCol >= 0) {
			board.setCell(exitRow, exitCol, FLOOR);
		}
	}

	/**
	 * Checks whether the player has won, meaning the exit is visible and the
	 * player is standing on it.
	 *
	 * @return {@code true} if the player has won, otherwise {@code false}
	 */
	public boolean playerWins() {
		return exitVisible && playerRow == exitRow && playerCol == exitCol;
	}

	/**
	 * Checks whether the player is standing on a coin, using a separate board
	 * that tracks which coins are left. If there is a coin, it is removed from
	 * that board so it can only be collected once.
	 *
	 * @param originalBoard the board that tracks which coins have not been
	 *                      collected yet; the player's cell is set to floor
	 * @return {@code true} if the player just collected a coin, otherwise
	 *         {@code false}
	 */
	public boolean playerOnCoin(Board originalBoard) {
		int temp = originalBoard.getCell(playerRow, playerCol);
		originalBoard.setCell(playerRow, playerCol, FLOOR); // Remove the coin from the original board
		//System.out.println(temp);
		return temp == COIN;
		//return false;
	}

	/** Finds the player's starting cell and saves its row and column. */
	private void findPlayer() {
		for (int r = 0; r < 6; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == PLAYER) {
					playerRow = r;
					playerCol = c;
					return;
				}
			}
		}

	}

	/**
	 * Finds the enemy's starting cell and saves its row and column. If there is
	 * no enemy, the exit is made visible right away.
	 */
	private void findEnemy() {
		enemyRow = -1;
		enemyCol = -1;
		for (int r = 0; r < 6; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == ENEMY) {
					enemyRow = r;
					enemyCol = c;
					return;
				}
			}
		}
		exitVisible = true; // If no enemy is found, the exit is visible from the start
	}

	/** Finds the exit cell and saves its row and column. */
	private void findExit() {
		for (int r = 0; r < 6; r++) {
			for (int c = 0; c < 10; c++) {
				if (board.getCell(r, c) == EXIT) {
					exitRow = r;
					exitCol = c;
					return;
				}
			}
		}
	}

	/**
	 * Tries to move the player one cell. The move is blocked by walls and the
	 * edge of the board. If the player moves onto the enemy, the enemy is caught,
	 * removed from the board, and the exit appears.
	 *
	 * @param dRow change in row: -1 for up, 1 for down, 0 for no change
	 * @param dCol change in column: -1 for left, 1 for right, 0 for no change
	 * @return {@code true} if the player moved, or {@code false} if the move was
	 *         blocked
	 */
	public boolean movePlayer(int dRow, int dCol) {
		int targetRow = playerRow + dRow;
		int targetCol = playerCol + dCol;
		int targetCell = board.getCell(targetRow, targetCol);

		// Check for Walls or Out of Bounds
		if (targetCell == WALL || targetCell == -1) {
			return false; // Movement blocked
		}

		boolean caughtEnemy = (targetCell == ENEMY);
		board.setCell(playerRow, playerCol, exitVisible && playerRow == exitRow && playerCol == exitCol ? EXIT : FLOOR);

		playerRow = targetRow;
		playerCol = targetCol;
		board.setCell(playerRow, playerCol, PLAYER);

		if (caughtEnemy) {
			enemyCaught = true;
			enemyRow = -1; // Remove enemy from the board
			enemyCol = -1;
			exitVisible = true;
			if (exitRow >= 0 && exitCol >= 0 && (playerRow != exitRow || playerCol != exitCol)) {
				board.setCell(exitRow, exitCol, EXIT);
			}
		}

		return true;
	}

	/**
	 * Moves the enemy one cell away from the player, if it can. The enemy looks
	 * at the four neighboring cells and moves to the one that is farthest from
	 * the player (measured in rows plus columns). It can move onto floor or coin
	 * cells, and a coin it walks over stays on the board. It only moves if that
	 * cell is farther away than where it is now, and it never moves onto the
	 * hidden exit.
	 *
	 * @return {@code true} if the enemy moved, or {@code false} if it stayed
	 *         still or has already been caught
	 */
	public boolean moveEnemy() {
		if (enemyCaught || enemyRow < 0 || enemyCol < 0) {
			return false;
		}

		int targetRow = enemyRow;
		int targetCol = enemyCol;
		int bestDistance = Math.abs(enemyRow - playerRow) + Math.abs(enemyCol - playerCol);
		int[] rowChanges = {-1, 1, 0, 0};
		int[] colChanges = {0, 0, -1, 1};

		// Check all four directions for the best move
		// Avoid moving onto the exit cell
		for (int i = 0; i < rowChanges.length; i++) {
			int candidateRow = enemyRow + rowChanges[i];
			int candidateCol = enemyCol + colChanges[i];
			if (candidateRow == exitRow && candidateCol == exitCol) {
				continue;
			}
			int cell = board.getCell(candidateRow, candidateCol);
			if (cell != FLOOR && cell != COIN) { // enemy can walk over coins
				continue;
			}

			int distance = Math.abs(candidateRow - playerRow) + Math.abs(candidateCol - playerCol);
			if (distance > bestDistance) {
				bestDistance = distance;
				targetRow = candidateRow;
				targetCol = candidateCol;
			}
		}

		if (targetRow == enemyRow && targetCol == enemyCol) {
			return false;
		}

		// Put back whatever the enemy was standing on (floor or coin)
		board.setCell(enemyRow, enemyCol, cellUnderEnemy);

		enemyRow = targetRow;
		enemyCol = targetCol;
		cellUnderEnemy = board.getCell(enemyRow, enemyCol); // remember it before covering it
		board.setCell(enemyRow, enemyCol, ENEMY);
		return true;
	}
}
