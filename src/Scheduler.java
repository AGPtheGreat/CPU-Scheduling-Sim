import java.util.*;

public class Scheduler {
	private List<Process> processes;
	private int timeQuantum; // Used for Round Robin
	private int simulationTime = 0; // Global time unit counter
	private boolean isPaused = false; // Track if simulation is paused

	private List<String> eventLog = new ArrayList<>(); // Store event messages here

	public Scheduler(List<Process> processes, int timeQuantum) {
		this.processes = processes;
		this.timeQuantum = timeQuantum;
	}

	public void reset() {
		eventLog.clear();
		simulationTime = 0;
	}

	private void logEvent(String message) {
		eventLog.add(message); // Add event message to the log
	}

	public List<String> getEventLog() {
		return eventLog;
	}

	public void updateSimulationTime(int time) {
		this.simulationTime = time;
		// Implement scheduling logic for each algorithm, e.g., round-robin or priority,
		// depending on the value of `simulationTime`.

	}

	public void fcfs() {

		for (Process p : processes) {
			// If the process hasn't arrived yet, we need to wait
			if (p.getArrivalTime() > simulationTime) {
				simulationTime = p.getArrivalTime(); // Move time to when the process arrives
				logEvent("Process " + p.getName() + " created and added to ready queue at time " + simulationTime);
			}

			// Transition from NEW to READY
			p.setState(Process.State.READY);

			// Calculate waiting time (current time - arrival time)
			p.setWaitTime(simulationTime - p.getArrivalTime());

			logEvent("Process " + p.getName() + " dispatched from ready queue at time " + simulationTime);
			// Move the process to RUNNING
			p.setState(Process.State.RUNNING);

			// Execute the CPU bursts
			while (p.hasMoreBursts()) {
				// Execute the CPU burst
				int cpuBurst = p.getCurrentCpuBurst();
				simulationTime += cpuBurst;
				logEvent("Process " + p.getName() + " moved to I/O queue at time " + simulationTime);
				p.moveToNextBurst(); // Move to the next burst

				// If there's an I/O burst, execute it
				if (p.hasMoreBursts()) {
					int ioBurst = p.getCurrentIoBurst();
					simulationTime += ioBurst;
					p.moveToNextBurst(); // Move to the next CPU burst after I/O
				}
			}

			// Update process finish time and turnaround time
			p.setFinishTime(simulationTime);
			p.setTurnaroundTime(p.getFinishTime() - p.getArrivalTime());
			logEvent("Process " + p.getName() + " completed at time " + simulationTime);

			// Transition to TERMINATED state
			p.setState(Process.State.TERMINATED);
		}
	}

	public void roundRobin() {
		Queue<Process> readyQueue = new LinkedList<>();
		Queue<Process> ioQueue = new LinkedList<>();
		int timeQuantumRemaining = timeQuantum;

		for (Process p : processes) {
			if (p.getArrivalTime() <= simulationTime) {
				readyQueue.add(p);
				logEvent("Process " + p.getName() + " created and added to ready queue at time " + simulationTime);
			}
		}

		while (!readyQueue.isEmpty() || !ioQueue.isEmpty()) {
			while (!readyQueue.isEmpty() && readyQueue.peek().getArrivalTime() <= simulationTime) {
				Process p = readyQueue.poll();
				logEvent("Process " + p.getName() + " dispatched from ready queue at time " + simulationTime);
				if (!p.startedRunning) {
					p.setResponseTime(simulationTime - p.getArrivalTime());
					p.startedRunning = true;
				}

				int cpuBurst = p.getCurrentCpuBurst();
				if (cpuBurst > timeQuantumRemaining) {
					simulationTime += timeQuantum; // Increment simulation time
					p.updateCurrentCpuBurst(cpuBurst - timeQuantumRemaining);
					readyQueue.add(p);
					logEvent("Process " + p.getName() + " preempted and returned to ready queue at time "
							+ simulationTime);
					timeQuantumRemaining = timeQuantum;
				} else {
					simulationTime += cpuBurst; // Increment simulation time
					p.moveToNextBurst();
					timeQuantumRemaining = timeQuantum;

					if (p.hasMoreBursts()) {
						int ioBurst = p.getCurrentIoBurst();
						ioQueue.add(p);
						logEvent("Process " + p.getName() + " moved to I/O queue at time " + simulationTime);
						p.moveToNextBurst();
					} else {
						p.setTurnaroundTime(simulationTime - p.getArrivalTime());
						p.setTerminated(true);
						logEvent("Process " + p.getName() + " completed at time " + simulationTime);
					}
				}
			}

			if (!ioQueue.isEmpty()) {
				Process ioProcess = ioQueue.poll();
				int ioBurst = ioProcess.getCurrentIoBurst();
				simulationTime += ioBurst; // Process I/O time, increment simulation time
				ioProcess.moveToNextBurst();
				readyQueue.add(ioProcess);
				logEvent("Process " + ioProcess.getName() + " completed I/O and returned to ready queue at time "
						+ simulationTime);
			}
		}
	}

	public void priorityScheduling() {
		Queue<Process> readyQueue = new LinkedList<>();
		Queue<Process> ioQueue = new LinkedList<>();

		while (true) {
			// Load ready processes based on arrival time
			for (Process p : processes) {
				if (p.getArrivalTime() <= simulationTime && !readyQueue.contains(p) && !p.isTerminated()) {
					readyQueue.add(p);
					logEvent("Process " + p.getName() + " created and added to ready queue at time " + simulationTime);
				}
			}

			// Break if no more processes to schedule
			if (readyQueue.isEmpty() && ioQueue.isEmpty())
				break;

			// Process ready queue
			if (!readyQueue.isEmpty()) {
				// Sort by priority
				List<Process> sortedReadyQueue = new ArrayList<>(readyQueue);
				sortedReadyQueue.sort(Comparator.comparingInt(Process::getPriority));
				Process p = sortedReadyQueue.get(0); // Highest priority process
				readyQueue.remove(p); // Remove from ready queue
				logEvent("Process " + p.getName() + " dispatched from ready queue at time " + simulationTime);

				// Set response time on first dispatch
				if (!p.startedRunning) {
					p.setResponseTime(simulationTime - p.getArrivalTime());
					p.startedRunning = true;
				}

				// Process CPU bursts and I/O
				int cpuBurst = p.getCurrentCpuBurst();
				simulationTime += cpuBurst; // Execute CPU burst
				p.moveToNextBurst();

				if (p.hasMoreBursts()) {
					ioQueue.add(p); // Add to I/O queue
					logEvent("Process " + p.getName() + " moved to I/O queue at time " + simulationTime);
					p.moveToNextBurst();
				} else {
					p.setTurnaroundTime(simulationTime - p.getArrivalTime());
					p.setTerminated(true);
					logEvent("Process " + p.getName() + " completed at time " + simulationTime);
				}
			}

			// Process I/O queue
			if (!ioQueue.isEmpty()) {
				Process ioProcess = ioQueue.poll();
				int ioBurst = ioProcess.getCurrentIoBurst();
				simulationTime += ioBurst;
				ioProcess.moveToNextBurst();
				readyQueue.add(ioProcess);
				logEvent("Process " + ioProcess.getName() + " completed I/O and returned to ready queue at time "
						+ simulationTime);
			}
		}
	}

}

//	public void priorityScheduling() {
//		processes.sort(Comparator.comparingInt(Process::getPriority));
//		Queue<Process> ioQueue = new LinkedList<>(); // Queue for I/O-bound processes
//		int currentTime = 0;
//
//		for (Process p : processes) {
//			if (currentTime < p.getArrivalTime()) {
//				currentTime = p.getArrivalTime();
//			}
//
//			// Set response time when the process first starts running
//			if (!p.startedRunning) {
//				p.setResponseTime(currentTime - p.getArrivalTime());
//			}
//
//			while (p.hasMoreBursts()) {
//				int cpuBurst = p.getCurrentCpuBurst();
//				currentTime += cpuBurst;
//				p.moveToNextBurst();
//
//				// After each CPU burst, check if there's an I/O burst
//				if (p.hasMoreBursts()) {
//					int ioBurst = p.getCurrentIoBurst();
//					ioQueue.add(p); // Place in I/O queue
//					p.moveToNextBurst(); // Advance to the next CPU burst after I/O
//				} else {
//					p.setTurnaroundTime(currentTime - p.getArrivalTime());
//				}
//			}
//
//			// Process the I/O queue
//			while (!ioQueue.isEmpty()) {
//				Process ioProcess = ioQueue.poll();
//				int ioBurst = ioProcess.getCurrentIoBurst();
//				currentTime += ioBurst; // Process I/O time
//				ioProcess.moveToNextBurst(); // Move to the next CPU burst after I/O
//				processes.add(ioProcess); // Add back to the CPU scheduling list
//			}
//		}
//	}

//	public void roundRobin() {
//	Queue<Process> readyQueue = new LinkedList<>(processes);
//	Queue<Process> ioQueue = new LinkedList<>(); // Queue for I/O-bound processes
//	int currentTime = 0;
//
//	while (!readyQueue.isEmpty() || !ioQueue.isEmpty()) {
//		Process p = readyQueue.poll();
//
//		if (p != null && p.hasMoreBursts()) {
//
//			// Set response time when the process first starts running
//			if (!p.startedRunning) {
//				p.setResponseTime(currentTime - p.getArrivalTime());
//			}
//
//			int cpuBurst = p.getCurrentCpuBurst();
//			int executionTime = Math.min(cpuBurst, timeQuantum);
//			currentTime += executionTime;
//			int remainingBurst = cpuBurst - executionTime;
//
//			// Update or complete the current CPU burst
//			if (remainingBurst > 0) {
//				p.updateCurrentCpuBurst(remainingBurst);
//				readyQueue.add(p); // Add back to the queue if not finished
//			} else {
//				p.moveToNextBurst(); // Move to the next burst if CPU burst completed
//
//				// Check if there's an I/O burst next, and move to I/O queue if so
//				if (p.hasMoreBursts()) {
//					int ioBurst = p.getCurrentIoBurst();
//					p.moveToNextBurst(); // Advance to the next CPU burst after I/O
//					ioQueue.add(p); // Place in I/O queue for its I/O burst duration
//				} else {
//					p.setTurnaroundTime(currentTime - p.getArrivalTime());
//				}
//			}
//		}
//
//		// Process the I/O queue
//		if (!ioQueue.isEmpty()) {
//			Process ioProcess = ioQueue.poll();
//			int ioBurst = ioProcess.getCurrentIoBurst();
//			currentTime += ioBurst; // Process I/O time
//			ioProcess.moveToNextBurst(); // Move to the next CPU burst after I/O
//			readyQueue.add(ioProcess); // Add back to the ready queue
//		}
//	}
//}
