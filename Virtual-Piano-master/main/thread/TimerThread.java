package main.thread;

public class TimerThread extends Thread {

	private TimedEvent event;
	

	public TimerThread(TimedEvent event) {
		this.event = event;
	}
	
	
	@Override
	public void run() {
		try {
			while (true)
				event.execute(); 
			                     
		} catch (InterruptedException e) {
			return; 
		}
	}
}
