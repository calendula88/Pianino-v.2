package main;


public interface PedalListener {
	/**
	 * Called when the pedal needs redraw.
	 * @param pedal
	 */
	public void pedalNeedsRedraw(Pedal pedal);
}
