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
    private JTextField simpleTaskIdField = new JTextField(5);
    private JTextField startHourField = new JTextField(3);
    private JTextField endHourField = new JTextField(3);
    private JTextField complexTaskIdField = new JTextField(5);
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
        panel.add(new JLabel("== Add Employee =="), c);

        c.gridx = 0; c.gridy = 1;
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


        c.gridx = 0; c.gridy = 2;
        panel.add(new JLabel("== Add Simple Task =="), c);

        c.gridx = 0; c.gridy = 3;
        panel.add(new JLabel("Task ID:"), c);
        c.gridx = 1;
        panel.add(simpleTaskIdField, c);
        c.gridx = 2;
        panel.add(new JLabel("Start Hour:"), c);
        c.gridx = 3;
        panel.add(startHourField, c);

        c.gridx = 0; c.gridy = 4;
        panel.add(new JLabel("End Hour:"), c);
        c.gridx = 1;
        panel.add(endHourField, c);
        JButton addSimpleTaskButton = new JButton("Add Simple Task");
        addSimpleTaskButton.addActionListener(e -> addSimpleTask());
        c.gridx = 2;
        panel.add(addSimpleTaskButton, c);


        c.gridx = 0; c.gridy = 5;
        panel.add(new JLabel("== Add Empty Complex Task =="), c);

        c.gridx = 0; c.gridy = 6;
        panel.add(new JLabel("Complex Task ID:"), c);
        c.gridx = 1;
        panel.add(complexTaskIdField, c);
        JButton addComplexTaskButton = new JButton("Add Complex Task");
        addComplexTaskButton.addActionListener(e -> addComplexTask());
        c.gridx = 2;
        panel.add(addComplexTaskButton, c);


        String[] columns = {"Employee", "Task ID", "Type", "Status", "Duration (h)"};
        tableModel = new DefaultTableModel(columns, 0);
        JTable table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(650, 150));
        c.gridx = 0; c.gridy = 7; c.gridwidth = 5;
        panel.add(scrollPane, c);

        JButton refreshButton = new JButton("Refresh Table");
        refreshButton.addActionListener(e -> refreshTable());
        c.gridy = 8; c.gridwidth = 1;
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
        panel.add(new JLabel("Available Simple Tasks:"), c);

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
            tasksManagement.addEmployee(new Employee(id, name));
            JOptionPane.showMessageDialog(this, "Employee added successfully!");
            employeeIdField.setText("");
            employeeNameField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID must be a number.");
        }
    }

    private void addSimpleTask() {
        try {
            int id = Integer.parseInt(simpleTaskIdField.getText().trim());
            int start = Integer.parseInt(startHourField.getText().trim());
            int end = Integer.parseInt(endHourField.getText().trim());
            if (end <= start) {
                JOptionPane.showMessageDialog(this, "End hour must be greater than start hour.");
                return;
            }
            SimpleTask task = new SimpleTask(id, "Uncompleted", start, end);
            tasksManagement.addTask(task);
            JOptionPane.showMessageDialog(this, "Simple Task added successfully!");
            simpleTaskIdField.setText("");
            startHourField.setText("");
            endHourField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID, Start Hour and End Hour must be numbers.");
        }
    }

    private void addComplexTask() {
        try {
            int id = Integer.parseInt(complexTaskIdField.getText().trim());
            ComplexTask task = new ComplexTask(id, "Uncompleted");
            tasksManagement.addTask(task);
            JOptionPane.showMessageDialog(this,
                    "Empty Complex Task added! Go to 'Build Complex Task' tab to add subtasks.");
            complexTaskIdField.setText("");
            refreshTable();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID must be a number.");
        }
    }

    private void refreshBuildComplexDropdowns() {
        complexTaskCombo.removeAllItems();
        DefaultListModel<Task> listModel = new DefaultListModel<>();
        for (Task task : tasksManagement.getAllTasks()) {
            if (task instanceof ComplexTask) {
                complexTaskCombo.addItem(task);
            }
            if (task instanceof SimpleTask) {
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
            JOptionPane.showMessageDialog(this, "Please select at least one Simple Task.");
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