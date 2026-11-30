package GroupProjectJava;

/**
 * Counts how many steps have been taken.
 */
public class StepCounter {
	private int steps;

	/**
	 * Returns the current number of steps.
	 *
	 * @return the step count
	 */
	public int getSteps() {
		return steps;
	}

	/**
	 * Adds one to the step count.
	 */
	public void increaseSteps() {
		steps++;
	}

	/**
	 * Sets the step count back to zero.
	 */
	public void resetSteps() {
		steps = 0;
	}

	/**
	 * Creates a step counter that starts at zero.
	 */
	public StepCounter() {
		steps = 0;
	}
}
