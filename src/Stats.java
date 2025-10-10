public class Stats {
    private int waitTime;
    private int responseTime;
    private int turnaroundTime;

    private static int totalWaitTime = 0;
    private static int totalResponseTime = 0;
    private static int totalTurnaroundTime = 0;
    private static int completedProcesses = 0;

    // Constructor
    public Stats(int waitTime, int responseTime, int turnaroundTime) {
        this.waitTime = waitTime;
        this.responseTime = responseTime;
        this.turnaroundTime = turnaroundTime;
        
        // Update cumulative totals and process count for averages
        totalWaitTime += waitTime;
        totalResponseTime += responseTime;
        totalTurnaroundTime += turnaroundTime;
        completedProcesses++;
    }

    // Getters
    public int getWaitTime() {
        return waitTime;
    }

    public int getResponseTime() {
        return responseTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    // Setters
    public void setWaitTime(int waitTime) {
        totalWaitTime -= this.waitTime; // Adjust the cumulative total
        this.waitTime = waitTime;
        totalWaitTime += waitTime;
    }

    public void setResponseTime(int responseTime) {
        totalResponseTime -= this.responseTime; // Adjust the cumulative total
        this.responseTime = responseTime;
        totalResponseTime += responseTime;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        totalTurnaroundTime -= this.turnaroundTime; // Adjust the cumulative total
        this.turnaroundTime = turnaroundTime;
        totalTurnaroundTime += turnaroundTime;
    }

    // Static methods to get average metrics
    public static double getAverageWaitTime() {
        return completedProcesses > 0 ? (double) totalWaitTime / completedProcesses : 0;
    }

    public static double getAverageResponseTime() {
        return completedProcesses > 0 ? (double) totalResponseTime / completedProcesses : 0;
    }

    public static double getAverageTurnaroundTime() {
        return completedProcesses > 0 ? (double) totalTurnaroundTime / completedProcesses : 0;
    }

    @Override
    public String toString() {
        return String.format("Wait Time: %d, Response Time: %d, Turnaround Time: %d", 
                              waitTime, responseTime, turnaroundTime);
    }

    // Reset method for cumulative stats, if needed for multiple simulations
    public static void resetStats() {
        totalWaitTime = 0;
        totalResponseTime = 0;
        totalTurnaroundTime = 0;
        completedProcesses = 0;
    }
}
