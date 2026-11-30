package GroupProjectJava;

/**
 * Stores the maze as a fixed 6-row by 10-column grid of integer cell codes.
 * <p>
 * Each cell holds one of the following codes:
 * <ul>
 * <li>{@code 0} - floor</li>
 * <li>{@code 1} - wall</li>
 * <li>{@code 2} - coin</li>
 * <li>{@code 5} - exit</li>
 * <li>{@code 6} - player</li>
 * <li>{@code 7} - enemy</li>
 * </ul>
 * Boards can be copied with {@link #clone()} so the game can keep an untouched
 * original for resetting the level.
 */
public class Board implements Cloneable {
	private final int COLUMNS = 10;
	private final int ROWS = 6;
	private Integer[][] grid;

	/** Step counter attached to this board. */
	public StepCounter stepCounter;

	/**
	 * Creates an empty 6 x 10 board. Cells have no value until they are set with
	 * {@link #setCell(int, int, int)}.
	 */
	public Board() {
		this.grid = new Integer[ROWS][COLUMNS];
	}

	/**
	 * Attaches a new {@link StepCounter}, starting at zero, to this board.
	 */
	public void setStepCounter() {
		stepCounter = new StepCounter();
	}

	/**
	 * Sets the value of one cell. Positions outside the board are ignored.
	 *
	 * @param row   the row index, from 0 to 5
	 * @param col   the column index, from 0 to 9
	 * @param value the cell code to store (see the class description)
	 */
	public void setCell(int row, int col, int value) {
		if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
			grid[row][col] = value;
		}
	}

	/**
	 * Returns the value of one cell.
	 *
	 * @param row the row index, from 0 to 5
	 * @param col the column index, from 0 to 9
	 * @return the cell code at that position, or {@code -1} if the position is
	 *         outside the board
	 */
	public int getCell(int row, int col) {
		if (row >= 0 && row < ROWS && col >= 0 && col < COLUMNS) {
			return grid[row][col];
		}
		return -1; // Return -1 or throw exception for out of bounds
	}

	/**
	 * Creates a copy of this board with the same cell values and a fresh step
	 * counter. Changing the copy does not change the original.
	 *
	 * @return a new board with the same contents
	 */
	@Override
	public Board clone() {
		Board copy = new Board();
		copy.setStepCounter();
		for (int r = 0; r < ROWS; r++) {
			for (int c = 0; c < COLUMNS; c++) {
				copy.setCell(r, c, this.grid[r][c]);
			}
		}
		return copy;
	}
}
