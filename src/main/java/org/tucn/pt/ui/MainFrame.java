package org.tucn.pt.ui;
import org.tucn.pt.model.ComplexTask;
import org.tucn.pt.model.Employee;
import org.tucn.pt.model.SimpleTask;
import org.tucn.pt.model.Task;
import org.tucn.pt.service.TasksManagement;
import org.tucn.pt.service.Utility;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private TasksManagement tasksManagement;
    private Utility utility;
    private JTextField employeeIdField = new JTextField(5);
    private JTextField employeeNameField = new JTextField(10);
    private JTextField taskIdField = new JTextField(5);
    private JComboBox<String> taskTypeCombo = new JComboBox<>(new String[]{"SimpleTask", "ComplexTask"});
    private JTextField startHourField = new JTextField(3);
    private JTextField endHourField = new JTextField(3);
    private DefaultTableModel tableModel;
    private JComboBox<Employee> assignEmployeeCombo = new JComboBox<>();
    private JComboBox<Task> assignTaskCombo = new JComboBox<>();
    private JComboBox<Employee> modifyEmployeeCombo = new JComboBox<>();
    private JComboBox<Task> modifyTaskCombo = new JComboBox<>();
    private JComboBox<Task> complexTaskCombo = new JComboBox<>();
    private JList<Task> availableSimpleTasksList = new JList<>();
    private JTextArea statisticsArea = new JTextArea(10, 40);

    public MainFrame(TasksManagement tasksManagement, Utility utility) {
        super("Task Management");
        this.tasksManagement = tasksManagement;
        this.utility = utility;
        prepareGUI();
    }

    private void prepareGUI() {
        this.setSize(750, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Add & View", prepareAddViewPanel());
        tabbedPane.addTab("Build Complex Task", prepareBuildComplexPanel());
        tabbedPane.addTab("Assign Task", prepareAssignPanel());
        tabbedPane.addTab("Modify Status", prepareModifyPanel());
        tabbedPane.addTab("Statistics", prepareStatisticsPanel());
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 1) refreshBuildComplexDropdowns();
            if (selectedIndex == 2) refreshAssignDropdowns();
            if (selectedIndex == 3) refreshModifyDropdowns();
        });
        this.add(tabbedPane);
        this.setVisible(true);
    }

    private JPanel prepareAddViewPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Employee ID:"), c);
        c.gridx = 1;
        panel.add(employeeIdField, c);
        c.gridx = 2;
        panel.add(new JLabel("Name:"), c);
        c.gridx = 3;
        panel.add(employeeNameField, c);
        JButton addEmployeeButton = new JButton("Add Employee");
        addEmployeeButton.addActionListener(e -> addEmployee());
        c.gridx = 4;
        panel.add(addEmployeeButton, c);
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Task ID:"), c);
        c.gridx = 1;
        panel.add(taskIdField, c);
        c.gridx = 2;
        panel.add(new JLabel("Type:"), c);
        c.gridx = 3;
        panel.add(taskTypeCombo, c);
        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("Start Hour:"), c);
        c.gridx = 1;
        panel.add(startHourField, c);
        c.gridx = 2;
        panel.add(new JLabel("End Hour:"), c);
        c.gridx = 3;
        panel.add(endHourField, c);
        JButton addTaskButton = new JButton("Add Task");
        addTaskButton.addActionListener(e -> addTask());
        c.gridx = 4;
        panel.add(addTaskButton, c);
        String[] columns = {"Employee", "Task ID", "Type", "Status", "Duration (h)"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(650, 150));
        c.gridx = 0; c.gridy = 3; c.gridwidth = 5;
        panel.add(scrollPane, c);
        JButton refreshButton = new JButton("Refresh Table");
        refreshButton.addActionListener(e -> refreshTable());
        c.gridy = 4; c.gridwidth = 1;
        panel.add(refreshButton, c);
        return panel;
    }

    private JPanel prepareBuildComplexPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Select Complex Task:"), c);
        c.gridx = 1;
        panel.add(complexTaskCombo, c);
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Available Tasks:"), c);
        availableSimpleTasksList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane listScrollPane = new JScrollPane(availableSimpleTasksList);
        listScrollPane.setPreferredSize(new Dimension(300, 150));
        c.gridx = 1; c.gridy = 1;
        panel.add(listScrollPane, c);
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshBuildComplexDropdowns());
        c.gridx = 0; c.gridy = 2;
        panel.add(refreshButton, c);
        JButton addSubtasksButton = new JButton("Add Selected Subtasks");
        addSubtasksButton.addActionListener(e -> addSubtasksToComplex());
        c.gridx = 1; c.gridy = 2;
        panel.add(addSubtasksButton, c);
        return panel;
    }

    private JPanel prepareAssignPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Employee:"), c);
        c.gridx = 1;
        panel.add(assignEmployeeCombo, c);
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Task:"), c);
        c.gridx = 1;
        panel.add(assignTaskCombo, c);
        JButton assignButton = new JButton("Assign Task");
        assignButton.addActionListener(e -> assignTask());
        c.gridx = 0; c.gridy = 2;
        panel.add(assignButton, c);
        return panel;
    }

    private JPanel prepareModifyPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.gridx = 0; c.gridy = 0;
        panel.add(new JLabel("Employee:"), c);
        c.gridx = 1;
        panel.add(modifyEmployeeCombo, c);
        c.gridx = 0; c.gridy = 1;
        panel.add(new JLabel("Task:"), c);
        c.gridx = 1;
        panel.add(modifyTaskCombo, c);
        JButton modifyButton = new JButton("Toggle Status");
        modifyButton.addActionListener(e -> toggleTaskStatus());
        c.gridx = 0; c.gridy = 2;
        panel.add(modifyButton, c);
        modifyEmployeeCombo.addActionListener(e -> loadEmployeeTasks());
        return panel;
    }

    private JPanel prepareStatisticsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        JButton filterButton = new JButton("Employees with duration > 40h");
        filterButton.addActionListener(e -> showFilteredEmployees());
        c.gridx = 0; c.gridy = 0;
        panel.add(filterButton, c);
        JButton statisticsButton = new JButton("Task statistics per employee");
        statisticsButton.addActionListener(e -> showStatistics());
        c.gridx = 1;
        panel.add(statisticsButton, c);
        JButton workDurationButton = new JButton("Work duration per employee");
        workDurationButton.addActionListener(e -> showWorkDurations());
        c.gridx = 2;
        panel.add(workDurationButton, c);
        statisticsArea.setEditable(false);
        c.gridx = 0; c.gridy = 1; c.gridwidth = 3;
        panel.add(new JScrollPane(statisticsArea), c);
        return panel;
    }

    private void addEmployee() {
        try {
            int id = Integer.parseInt(employeeIdField.getText().trim());
            String name = employeeNameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a name.");
                return;
            }
            for (Employee existing : tasksManagement.getMap().keySet()) {
                if (existing.getIdEmployee() == id) {
                    JOptionPane.showMessageDialog(this, "Employee with ID " + id + " already exists.");
                    return;
                }
            }
            tasksManagement.addEmployee(new Employee(id, name));
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
            employeeIdField.setText("");
            employeeNameField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID must be a number.");
        }
    }

    private void addTask() {
        try {
            int id = Integer.parseInt(taskIdField.getText().trim());
            for (Task existing : tasksManagement.getAllTasks()) {
                if (existing.getIdTask() == id) {
                    JOptionPane.showMessageDialog(this, "Task with ID " + id + " already exists.");
                    return;
                }
            }
            String type = (String) taskTypeCombo.getSelectedItem();
            Task task;
            if ("SimpleTask".equals(type)) {
                int start = Integer.parseInt(startHourField.getText().trim());
                int end = Integer.parseInt(endHourField.getText().trim());
                if (start < 0 || start > 23 || end < 1 || end > 24) {
                    JOptionPane.showMessageDialog(this, "Hours must be between 0 and 24.");
                    return;
                }
                if (start >= end) {
                    JOptionPane.showMessageDialog(this, "Start hour must be less than end hour.");
                    return;
                }
                task = new SimpleTask(id, "Uncompleted", start, end);
            } else {
                task = new ComplexTask(id, "Uncompleted");
            }
            tasksManagement.addTask(task);
            JOptionPane.showMessageDialog(this, "Task added successfully!");
            taskIdField.setText("");
            startHourField.setText("");
            endHourField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Start Hour and End Hour must be numbers.");
        }
    }

    private void refreshBuildComplexDropdowns() {
        complexTaskCombo.removeAllItems();
        for (Task task : tasksManagement.getAllTasks()) {
            if (task instanceof ComplexTask) {
                complexTaskCombo.addItem(task);
            }
        }
        updateAvailableTasksList();
        complexTaskCombo.addActionListener(e -> updateAvailableTasksList());
    }

    private void updateAvailableTasksList() {
        Task selected = (Task) complexTaskCombo.getSelectedItem();
        DefaultListModel<Task> listModel = new DefaultListModel<>();
        for (Task task : tasksManagement.getAllTasks()) {
            if (selected == null || task.getIdTask() != selected.getIdTask()) {
                listModel.addElement(task);
            }
        }
        availableSimpleTasksList.setModel(listModel);
    }

    private void addSubtasksToComplex() {
        ComplexTask complexTask = (ComplexTask) complexTaskCombo.getSelectedItem();
        List<Task> selectedTasks = availableSimpleTasksList.getSelectedValuesList();
        if (complexTask == null) {
            JOptionPane.showMessageDialog(this, "Please select a Complex Task.");
            return;
        }
        if (selectedTasks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please select at least one task.");
            return;
        }
        for (Task subtask : selectedTasks) {
            complexTask.addTask(subtask);
        }
        tasksManagement.saveData();
        JOptionPane.showMessageDialog(this, selectedTasks.size() + " subtask(s) added to " + complexTask);
        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (Map.Entry<Employee, List<Task>> entry : tasksManagement.getMap().entrySet()) {
            Employee employee = entry.getKey();
            if (entry.getValue().isEmpty()) {
                tableModel.addRow(new Object[]{employee.getName(), "-", "-", "-", "-"});
            }
            for (Task task : entry.getValue()) {
                tableModel.addRow(new Object[]{
                        employee.getName(),
                        task.getIdTask(),
                        task.getClass().getSimpleName(),
                        task.getStatusTask(),
                        task.estimateDuration()
                });
                if (task instanceof ComplexTask) {
                    for (Task subtask : ((ComplexTask) task).getSubtasks()) {
                        tableModel.addRow(new Object[]{
                                "  └ subtask",
                                subtask.getIdTask(),
                                subtask.getClass().getSimpleName(),
                                subtask.getStatusTask(),
                                subtask.estimateDuration()
                        });
                    }
                }
            }
        }
    }

    private void refreshAssignDropdowns() {
        assignEmployeeCombo.removeAllItems();
        assignTaskCombo.removeAllItems();
        for (Employee employee : tasksManagement.getMap().keySet()) {
            assignEmployeeCombo.addItem(employee);
        }
        for (Task task : tasksManagement.getAllTasks()) {
            assignTaskCombo.addItem(task);
        }
    }

    private void refreshModifyDropdowns() {
        modifyEmployeeCombo.removeAllItems();
        modifyTaskCombo.removeAllItems();
        for (Employee employee : tasksManagement.getMap().keySet()) {
            modifyEmployeeCombo.addItem(employee);
        }
    }

    private void loadEmployeeTasks() {
        modifyTaskCombo.removeAllItems();
        Employee employee = (Employee) modifyEmployeeCombo.getSelectedItem();
        if (employee != null && tasksManagement.getMap().get(employee) != null) {
            for (Task task : tasksManagement.getMap().get(employee)) {
                modifyTaskCombo.addItem(task);
                if (task instanceof ComplexTask) {
                    for (Task subtask : ((ComplexTask) task).getSubtasks()) {
                        modifyTaskCombo.addItem(subtask);
                    }
                }
            }
        }
    }

    private void assignTask() {
        Employee employee = (Employee) assignEmployeeCombo.getSelectedItem();
        Task task = (Task) assignTaskCombo.getSelectedItem();
        if (employee == null || task == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee and a task.");
            return;
        }
        List<Task> assignedTasks = tasksManagement.getMap().get(employee);
        for (Task assignedTask : assignedTasks) {
            if (assignedTask.getIdTask() == task.getIdTask()) {
                JOptionPane.showMessageDialog(this, "This task is already assigned to " + employee.getName() + ".");
                return;
            }
        }
        tasksManagement.assignTaskToEmployee(employee.getIdEmployee(), task);
        JOptionPane.showMessageDialog(this, "Task assigned successfully!");
        refreshTable();
    }

    private void toggleTaskStatus() {
        Employee employee = (Employee) modifyEmployeeCombo.getSelectedItem();
        Task task = (Task) modifyTaskCombo.getSelectedItem();
        if (employee == null || task == null) {
            JOptionPane.showMessageDialog(this, "Please select an employee and a task.");
            return;
        }
        String oldStatus = task.getStatusTask();
        tasksManagement.modifyTaskStatus(employee.getIdEmployee(), task.getIdTask());
        String newStatus = oldStatus.equals("Completed") ? "Uncompleted" : "Completed";
        JOptionPane.showMessageDialog(this, "Status changed from " + oldStatus + " to " + newStatus);
        refreshTable();
        loadEmployeeTasks();
    }

    private void showFilteredEmployees() {
        List<String> names = utility.filterEmployees();
        if (names.isEmpty()) {
            statisticsArea.setText("No employees with work duration greater than 40 hours.");
            return;
        }
        StringBuilder sb = new StringBuilder("Employees with work duration > 40h:\n\n");
        for (String name : names) {
            sb.append("- ").append(name).append("\n");
        }
        statisticsArea.setText(sb.toString());
    }

    private void showStatistics() {
        Map<String, Map<String, Integer>> stats = utility.computeEmployeeTasks();
        StringBuilder sb = new StringBuilder("Task statistics per employee:\n\n");
        for (Map.Entry<String, Map<String, Integer>> entry : stats.entrySet()) {
            sb.append(entry.getKey()).append(":\n");
            sb.append("  Completed: ").append(entry.getValue().get("Completed")).append("\n");
            sb.append("  Uncompleted: ").append(entry.getValue().get("Uncompleted")).append("\n\n");
        }
        statisticsArea.setText(sb.toString());
    }

    private void showWorkDurations() {
        StringBuilder sb = new StringBuilder("Work duration per employee (completed tasks only):\n\n");
        for (Employee employee : tasksManagement.getMap().keySet()) {
            int duration = tasksManagement.calculateEmployeeWorkDuration(employee.getIdEmployee());
            sb.append(employee.getName()).append(": ").append(duration).append("h\n");
        }
        statisticsArea.setText(sb.toString());
    }
}