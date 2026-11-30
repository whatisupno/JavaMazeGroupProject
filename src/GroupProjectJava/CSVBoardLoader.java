package GroupProjectJava;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * Loads a level from a comma-separated values (CSV) file.
 * <p>
 * The file should have 6 lines with 10 comma-separated cell codes on each
 * line, for example:
 *
 * <pre>
 * 2,0,0,0,1,0,0,1,0,2
 * 0,1,0,0,1,0,0,1,0,0
 * 6,1,0,0,1,0,0,1,0,0
 * 0,1,0,0,0,7,0,0,0,0
 * 0,0,0,1,1,1,2,0,0,1
 * 2,0,0,0,0,1,0,5,0,1
 * </pre>
 *
 * Extra lines or columns are ignored. See {@link Board} for what each code
 * means.
 */
public class CSVBoardLoader implements BoardLoader {

	/**
	 * Creates a CSV board loader.
	 */
	public CSVBoardLoader() {
	}

	/**
	 * Reads a CSV level file and builds a board from it. If the file cannot be
	 * read or contains a value that is not a number, an error message is printed
	 * and the cells read so far are returned.
	 *
	 * @param filename the path of the CSV file to read
	 * @return the board described by the file
	 */
	@Override
	public Board load(String filename) {
		Board board = new Board();
		board.setStepCounter();
		String line;
		int row = 0;

		try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
			while ((line = br.readLine()) != null && row < 6) {
				String[] values = line.split(",");
				for (int col = 0; col < values.length && col < 10; col++) {
					int cellType = Integer.parseInt(values[col].trim());
					board.setCell(row, col, cellType);
				}
				row++;
			}
		} catch (IOException | NumberFormatException e) {
			System.err.println("Error loading level: " + e.getMessage());
		}
		return board;
	}
}
