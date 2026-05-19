package main.util;

import java.awt.Image;
import java.awt.image.ImageObserver;


public class NullImageObserver implements ImageObserver {

	public NullImageObserver() {
	}
	
	public boolean imageUpdate(Image img, int infoflags, int x, int y,
			int width, int height) {
		return false; // don't care!!  false or true?
	}

}
