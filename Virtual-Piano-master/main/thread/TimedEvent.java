package main.thread;

import java.lang.reflect.InvocationTargetException;

import javax.swing.SwingUtilities;

import util.ErrorHandler;
import util.Utilities;


public class TimedEvent {

	static public final int MAX_SHORT_DELAY_MILLIS = 1000;
	
	private Runnable runnable;
	private int delay;
	
	
	public TimedEvent(Runnable runnable, int delay) {
		this.runnable = runnable;
		this.delay = delay;
	}
	
	
	public void execute() throws InterruptedException {
		
		longWait(delay);

		runnable.run();
	}
		

	public synchronized void longWait(int delay) throws InterruptedException {


		int n = delay / TimedEvent.MAX_SHORT_DELAY_MILLIS; 
		for (int i = 0; i < n; i++)
			wait(TimedEvent.MAX_SHORT_DELAY_MILLIS);


		int remaining = delay % TimedEvent.MAX_SHORT_DELAY_MILLIS;
		if (remaining > 0)
			wait(remaining);

	}
	
}
