import java.util.ArrayList;
import java.util.List;

public class Process {
	public enum State {
		NEW, READY, RUNNING, WAITING, TERMINATED
	}

	private int pid; // Process ID
	private String name;
	private State state;
	private int arrivalTime;
	private int finishTime;
	private int turnaroundTime;
	private int waitTime;
	private int ioWaitTime;
	private int responseTime = -1; // default value, indicates process has not started
	public boolean startedRunning = false;	// tracks if process has started to run or not
	private int priority;
	private boolean terminated;

	private List<Integer> cpuBursts;
	private List<Integer> ioBursts;
	private int burstIndex = 0;        // Track the current CPU/IO burst index

	public Process(int pid, String name, int arrivalTime, int priority, List<Integer> cpuBursts,
			List<Integer> ioBursts) {
		this.pid = pid;
		this.name = name;
		this.arrivalTime = arrivalTime;
		this.priority = priority;
		this.cpuBursts = new ArrayList<>(cpuBursts);
		this.ioBursts = new ArrayList<>(ioBursts);
		this.state = State.NEW; // Initialize to NEW state
	}

	// Getters and Setters
	public int getPid() {
		return pid;
	}

	public String getName() {
		return name;
	}

	public State getState() {
		return state;
	}

	public void setState(State state) {
		this.state = state;
	}

	public boolean isTerminated() {
		return terminated;
	}

	public void setTerminated(boolean terminated) {
		this.terminated = terminated;
	}

	public int getArrivalTime() {
		return arrivalTime;
	}

	public int getFinishTime() {
		return finishTime;
	}

	public void setFinishTime(int time) {
		this.finishTime = time;
	}

	public int getTurnaroundTime() {
		return turnaroundTime;
	}

	public void setTurnaroundTime(int time) {
		this.turnaroundTime = time;
	}

	public int getWaitTime() {
		return waitTime;
	}

	public void setWaitTime(int time) {
		this.waitTime = time;
	}

	public int getIoWaitTime() {
		return ioWaitTime;
	}

	public void setIoWaitTime(int time) {
		this.ioWaitTime = time;
	}
	
	// Getters and setters for responseTime
    public int getResponseTime() {
        return responseTime;
    }

    public void setResponseTime(int responseTime) {
        if (!startedRunning) {  // Only set once, when the process first runs
            this.responseTime = responseTime;
            startedRunning = true;
        }
    }

	public int getPriority() {
		return priority;
	}

	// Get the current CPU burst
    public int getCurrentCpuBurst() {
        return burstIndex < cpuBursts.size() ? cpuBursts.get(burstIndex) : 0;
    }

    // Update the current CPU burst after partial execution
    public void updateCurrentCpuBurst(int remainingBurst) {
        if (burstIndex < cpuBursts.size()) {
            cpuBursts.set(burstIndex, remainingBurst);
        }
    }

    // Get the current I/O burst (following the current CPU burst)
    public int getCurrentIoBurst() {
        return burstIndex < ioBursts.size() ? ioBursts.get(burstIndex) : 0;
    }

    // Move to the next burst (advance CPU and I/O bursts in sequence)
    public void moveToNextBurst() {
        burstIndex++;
    }

    // Check if there are more bursts
    public boolean hasMoreBursts() {
        return burstIndex < cpuBursts.size();
    }

    // Reset burst index (useful if you rerun scheduling with the same processes)
    public void resetBursts() {
        burstIndex = 0;
    }
//	// Move to the next CPU or I/O burst
//	public boolean nextCpuBurst() {
//		if (currentCpuBurst < cpuBursts.size() - 1) {
//			currentCpuBurst++;
//			return true;
//		}
//		return false;
//	}

//	public boolean nextIoBurst() {
//		if (currentIoBurst < ioBursts.size() - 1) {
//			currentIoBurst++;
//			return true;
//		}
//		return false;
//	}
//
//	// Check if process is finished
//	public boolean isFinished() {
//		return currentCpuBurst >= cpuBursts.size();
//	}

	@Override
	public String toString() {
		return String.format("PID: %d, Name: %s, State: %s, Arrival Time: %d", pid, name, state, arrivalTime);
	}
}
