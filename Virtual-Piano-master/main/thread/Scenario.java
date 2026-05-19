package main.thread;

import java.util.List;


public class Scenario {
	
	private List<TimedEvent> events;

	public Scenario(List<TimedEvent> events) {
		this.events = events;
	}
	
	public void execute() throws InterruptedException {
		for (TimedEvent event: events)
			event.execute(); // InterruptedException may be thrown here
	}
	
}
