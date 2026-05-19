package main.thread;


public class ScenarioThread extends Thread {

	private Scenario scenario;
	

	public ScenarioThread(Scenario scenario) {
		this.scenario = scenario;
	}
	

	@Override
	public void run() {
		try {
			scenario.execute();
		} catch (InterruptedException e) {
			return;
		}
	}
	
}
