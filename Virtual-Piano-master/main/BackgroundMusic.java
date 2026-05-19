package main;

import music.MusicManager;
import resource.MusicResource;


public class BackgroundMusic {

	private MusicResource musicResource;
	
	/**
	 * Default constructor.
	 */
	public BackgroundMusic() {
		this.musicResource = MusicResource.getInstance(MusicResource.BACKGROUND);
	}

	/**
	 * Plays the music.  Stops the currently running music.
	 */
	public void play() {
		musicResource.play();
	}
	
}
