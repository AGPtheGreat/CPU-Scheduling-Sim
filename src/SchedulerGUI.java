import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class SchedulerGUI extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	private JTextArea outputArea;
	private JComboBox<String> algorithmDropdown;
	private JButton runButton;

	// Components to visualize CPU, Ready Queue, I/O Device, and I/O Queue
	private JLabel cpuLabel;
	private JList<String> readyQueueList;
	private JLabel ioDeviceLabel;
	private JList<String> ioQueueList;

	private List<Process> processes;
	private Scheduler scheduler;
	
	private JTextArea logTextArea;

	private Timer simulationTimer;
	private int simulationTime = 0;

	private JButton startButton;
	private JButton pauseButton;
	private JButton resumeButton;

	/**
	 * Create the frame.
	 */
	public SchedulerGUI(List<Process> processes, Scheduler scheduler) {
		this.processes = processes;
		this.scheduler = scheduler;

		setTitle("CPU Scheduling Simulator");
		setSize(1100, 700);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		getContentPane().setLayout(new BorderLayout());

		// Dropdown menu for selecting scheduling algorithm
		String[] algorithms = { "First Come First Serve", "Round Robin", "Priority Scheduling" };
		algorithmDropdown = new JComboBox<>(algorithms);

		// Run button to execute the selected scheduling algorithm
		runButton = new JButton("Run Simulation");
		runButton.addActionListener(new RunButtonListener());

		// Top panel for algorithm selection and button
		JPanel topPanel = new JPanel();
		topPanel.add(new JLabel("Select Scheduling Algorithm:"));
		topPanel.add(algorithmDropdown);
		topPanel.add(runButton);

		// Center panel to display CPU, Ready Queue, I/O Device, and I/O Queue
		JPanel centerPanel = new JPanel(new GridLayout(2, 2, 10, 10));

		// CPU visualization
		cpuLabel = new JLabel("CPU: Idle", SwingConstants.CENTER);
		cpuLabel.setBorder(BorderFactory.createTitledBorder("CPU"));
		centerPanel.add(cpuLabel);

		// Ready Queue visualization
		readyQueueList = new JList<>(new DefaultListModel<>());
		JScrollPane readyQueuePane = new JScrollPane(readyQueueList);
		readyQueuePane.setBorder(BorderFactory.createTitledBorder("Ready Queue"));
		centerPanel.add(readyQueuePane);

		// I/O Device visualization
		ioDeviceLabel = new JLabel("I/O Device: Idle", SwingConstants.CENTER);
		ioDeviceLabel.setBorder(BorderFactory.createTitledBorder("I/O Device"));
		centerPanel.add(ioDeviceLabel);

		// I/O Queue visualization
		ioQueueList = new JList<>(new DefaultListModel<>());
		JScrollPane ioQueuePane = new JScrollPane(ioQueueList);
		ioQueuePane.setBorder(BorderFactory.createTitledBorder("I/O Queue"));
		centerPanel.add(ioQueuePane);

		// Output area for displaying scheduling results
		outputArea = new JTextArea();
		outputArea.setEditable(false);
		JScrollPane outputPane = new JScrollPane(outputArea);
		outputPane.setBorder(BorderFactory.createTitledBorder("Scheduling Results"));

		
		logTextArea = new JTextArea(10, 30);
        logTextArea.setEditable(false);
        JScrollPane logScrollPane = new JScrollPane(logTextArea);
        logScrollPane.setBorder(BorderFactory.createTitledBorder("Output Log"));
		
		// Timer to control the simulation pace
		simulationTimer = new Timer(1000, new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				advanceSimulation();
			}
		});

		startButton = new JButton("Start");
		pauseButton = new JButton("Pause");
		resumeButton = new JButton("Resume");

		startButton.addActionListener(e -> startSimulation());
		pauseButton.addActionListener(e -> pauseSimulation());
		resumeButton.addActionListener(e -> resumeSimulation());

		JPanel controlPanel = new JPanel();
		controlPanel.add(startButton);
		controlPanel.add(pauseButton);
		controlPanel.add(resumeButton);

		topPanel.add(controlPanel);
	
		centerPanel.add(logScrollPane);
	
		// Add panels to the frame
		getContentPane().add(topPanel, BorderLayout.NORTH);
		getContentPane().add(centerPanel, BorderLayout.CENTER);
		getContentPane().add(outputPane, BorderLayout.SOUTH);

	}

	private void startSimulation() {
		simulationTime = 0; // Reset simulation time
		simulationTimer.start();
	}

	private void pauseSimulation() {
		simulationTimer.stop();
	}

	private void resumeSimulation() {
		simulationTimer.start();
	}

	private void advanceSimulation() {
		simulationTime++;
		scheduler.updateSimulationTime(simulationTime); // Update scheduler
		updateVisualization(); // Refresh the display with current process states
	}
	
	public void reset() {
		readyQueueList.clearSelection();
		ioQueueList.clearSelection();
	}
	
	private void updateLogDisplay() {
        StringBuilder logContent = new StringBuilder();
        for (String logEntry : scheduler.getEventLog()) {
            logContent.append(logEntry).append("\n");
        }
        logTextArea.setText(logContent.toString());
    }

	// Inner class to handle the run button click event
	private class RunButtonListener implements ActionListener {
		@Override
		public void actionPerformed(ActionEvent e) {
			String selectedAlgorithm = (String) algorithmDropdown.getSelectedItem();
			runSelectedAlgorithm(selectedAlgorithm);
		}
	}

	// Run the appropriate scheduling algorithm based on user selection
	private void runSelectedAlgorithm(String algorithm) {
		scheduler.reset();
		
		processes.forEach(p -> {
			p.setWaitTime(0);
			p.setTurnaroundTime(0);
			p.setResponseTime(-1);
		});

		switch (algorithm) {
		case "First Come First Serve":
			scheduler.fcfs();
			break;
		case "Round Robin":
			scheduler.roundRobin();
			break;
		case "Priority Scheduling":
			scheduler.priorityScheduling();
			break;
		}

		displayProcesses(processes);
		updateLogDisplay();
		updateVisualization(); // Update the components' state
	}

	// Display the scheduling results in the output area
	private void displayProcesses(List<Process> processes) {
		StringBuilder sb = new StringBuilder();
		sb.append("Process Scheduling Results:\n");
		for (Process p : processes) {
			sb.append(String.format("Process ID: %d Process: %s: Turnaround Time = %d, Waiting Time = %d, Response Time = %d\n",
					p.getPid(), p.getName(), p.getTurnaroundTime(), p.getWaitTime(), p.getResponseTime()));
		}
		outputArea.setText(sb.toString());
	}

	private void updateVisualization() {
		DefaultListModel<String> readyModel = (DefaultListModel<String>) readyQueueList.getModel();
		DefaultListModel<String> ioModel = (DefaultListModel<String>) ioQueueList.getModel();

		readyModel.clear();
		ioModel.clear();
		cpuLabel.setText("CPU: Idle");
		ioDeviceLabel.setText("I/O Device: Idle");

		for (Process p : processes) {
			switch (p.getState()) {
			case READY -> readyModel.addElement(p.getName() + " (READY)");
			case RUNNING -> cpuLabel.setText("CPU: " + p.getName());
			case WAITING -> ioModel.addElement(p.getName() + " (WAITING)");
			case TERMINATED -> System.out.println(p.getName() + " TERMINATED");
			}
		}
	}

}
