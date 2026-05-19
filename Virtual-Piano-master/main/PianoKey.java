package main;

import java.awt.Color;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

import music.MusicManager;
import music.MusicalNote;


public class PianoKey {

	public static final Color COLOR_KEY_FRAME = new Color(0.0f, 0.0f, 0.0f); // frame / edge of keys
	
	public static final Color COLOR_NORMAL_PLAIN = new Color(1.0f, 1.0f, 1.0f);
	public static final Color COLOR_DOWN_PLAIN = new Color(1.0f, 1.0f, 0.5f); // light yellow
	public static final Color COLOR_NORMAL_CHROMATIC = new Color(0.0f, 0.0f, 0.0f);
	public static final Color COLOR_DOWN_CHROMATIC = new Color(0.5f, 0.5f, 0.2f); // dark yellow
	
	private Piano piano;
	
	private int no;
	private int pitchOffset;
	private boolean isChromatic;
	private Rectangle bounds;
	private boolean isDown;


	private List<PianoKeyListener> listeners;


	public PianoKey(Piano piano, int no) {
		this.piano = piano;
		this.no = no;
		this.pitchOffset = no;
		this.isChromatic = MusicalNote.isChromatic(pitchOffset);
		this.bounds = null;
		this.isDown = false; // initially, no key is down (pressed)
		
		this.listeners = new ArrayList<PianoKeyListener>();
	}
	

	public boolean containPoint(Point point) {
		return bounds.contains(point);
	}


	public Color getFillColor() {
		return (isChromatic) ?
				((isDown) ? PianoKey.COLOR_DOWN_CHROMATIC : PianoKey.COLOR_NORMAL_CHROMATIC)
				:
				((isDown) ? PianoKey.COLOR_DOWN_PLAIN : PianoKey.COLOR_NORMAL_PLAIN);
	}

	public Rectangle getBounds() {
		return bounds;
	}
	
	public boolean isChromatic() {
		return isChromatic;
	}
	
	public boolean isDown() {
		return isDown; 
	}
	
	public int getPitch() {
		return pitchOffset + piano.getBasePitch();
	}
	
	public int getNo() {
		return no;
	}
	


	public void setBounds(Rectangle bounds) {
		this.bounds = bounds;
	}
	

	public void setDown(boolean isDown) {
		if (!this.isDown && isDown) {
			MusicManager.getInstance().playNote(getPitch());
		} else if (this.isDown && !isDown) {

			MusicManager.getInstance().stopNote(getPitch());
		}
			
		this.isDown = isDown;
		fireNeedsRedraw(); // even though isDown doesn't change 
	}
	
	/*########################################################################
	 *  L I S T E N E R S
	 *########################################################################*/

	/**
	 * Registers the specified listener with this.
	 * @param listener
	 */
	public void addListener(PianoKeyListener listener) {
		listeners.add(listener);
	}
	
	/**
	 * Removes the specified listener.
	 * @param listener
	 */
	public void removeListener(PianoKeyListener listener) {
		listeners.remove(listener);
	}
	
	/**
	 * Fires pianoKeyNeedsRedraw method in the registered listeners.
	 */
	private void fireNeedsRedraw() {
		for (PianoKeyListener listener: listeners)
			listener.pianoKeyNeedsRedraw(this);
	}
}
