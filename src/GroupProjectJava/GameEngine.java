package GroupProjectJava;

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

	// Cell Type Constants
	private static final int FLOOR = 0;
	private static final int WALL = 1;
	private static final int COIN = 2;
	private static final int EXIT = 5;
	private static final int PLAYER = 6;
	private static final int ENEMY = 7;

	public GameEngine(Board board) {
		this.board = board;
		findPlayer();
		findExit();
		findEnemy();
		if (enemyRow >= 0 && enemyCol >= 0) {
			board.setCell(exitRow, exitCol, FLOOR);
		}
	}

	public boolean playerWins() {
		return exitVisible && playerRow == exitRow && playerCol == exitCol;
	}

	public boolean playerOnCoin(Board originalBoard) {
		int temp = originalBoard.getCell(playerRow, playerCol);
		originalBoard.setCell(playerRow, playerCol, FLOOR); // Remove the coin from the original board
		//System.out.println(temp);
		return temp == COIN;
		//return false;
	}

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
	 * Attempts to move the player.
	 * 
	 * @param dRow Change in row (-1, 0, 1)
	 * @param dCol Change in column (-1, 0, 1)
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
			if (board.getCell(candidateRow, candidateCol) != FLOOR) {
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
		
		if(board.getCell(enemyRow,enemyCol) == COIN) 
			board.setCell(enemyRow, enemyCol, COIN);	
		else 
			board.setCell(enemyRow, enemyCol, FLOOR);
			
		
		enemyRow = targetRow;
		enemyCol = targetCol;
		board.setCell(enemyRow, enemyCol, ENEMY);
		return true;
	}
}
