import java.util.*;

public class Main {
    public static void main(String[] args) {
        List<Process> processes = loadProcessesFromFile("src/processes.txt");
        Scheduler scheduler = new Scheduler(processes, 4);  // Example time quantum for Round Robin

        // Launch the GUI with the processes and scheduler
        SchedulerGUI gui = new SchedulerGUI(processes, scheduler);
        gui.setVisible(true);
    }

    private static List<Process> loadProcessesFromFile(String filename) {
        List<Process> processes = new ArrayList<>();
        try (Scanner scanner = new Scanner(new java.io.File(filename))) {
            int pid = 0;  // Track process index for PID
            while (scanner.hasNextLine()) {
                String[] parts = scanner.nextLine().split(",");
                String name = parts[0];
                int arrivalTime = Integer.parseInt(parts[1]);
                int priority = Integer.parseInt(parts[2]);

                List<Integer> cpuBursts = Arrays.stream(parts[3].split(" "))
                        .map(Integer::parseInt).toList();
                List<Integer> ioBursts = Arrays.stream(parts[4].split(" "))
                        .map(Integer::parseInt).toList();

                Process process = new Process(pid++, name, arrivalTime, priority, cpuBursts, ioBursts);
                processes.add(process);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return processes;
    }

}
