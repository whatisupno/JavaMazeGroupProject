package GroupProjectJava;

/**
 * Loads a {@link Board} from a file. Implementations decide which file format
 * they read.
 *
 * @see CSVBoardLoader
 */
public interface BoardLoader {
	/**
	 * Reads a level file and builds a board from it.
	 *
	 * @param filename the path of the level file to read
	 * @return the board described by the file
	 */
	Board load(String filename);
}
