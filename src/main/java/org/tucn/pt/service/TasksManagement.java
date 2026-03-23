package org.tucn.pt.service;

import org.tucn.pt.model.ComplexTask;
import org.tucn.pt.model.Employee;
import org.tucn.pt.model.Task;
import org.tucn.pt.repository.TasksManagementRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TasksManagement {

    private Map<Employee, List<Task>> map;
    private List<Task> allTasks;
    private TasksManagementRepository repository;

    public TasksManagement(TasksManagementRepository repository) {
        this.repository = repository;
        this.map = repository.loadMap();
        this.allTasks = repository.loadAllTasks();
    }

    public void addEmployee(Employee employee) {
        if (!map.containsKey(employee)) {
            map.put(employee, new ArrayList<>());
            saveData();
        } else {
            System.err.println("Employee with id " + employee.getIdEmployee() + " already exists.");
        }
    }

    public void addTask(Task task) {
        for (Task existingTask : allTasks) {
            if (existingTask.getIdTask() == task.getIdTask()) {
                System.err.println("Task with id " + task.getIdTask() + " already exists.");
                return;
            }
        }
        allTasks.add(task);
        saveData();
    }

    public void assignTaskToEmployee(int idEmployee, Task task) {
        for (Employee employee : map.keySet()) {
            if (employee.getIdEmployee() == idEmployee) {
                for (Task assignedTask : map.get(employee)) {
                    if (assignedTask.getIdTask() == task.getIdTask()) {
                        System.err.println("Task already assigned to this employee.");
                        return;
                    }
                }
                map.get(employee).add(task);
                saveData();
                return;
            }
        }
        System.err.println("Employee with id " + idEmployee + " not found.");
    }

    public int calculateEmployeeWorkDuration(int idEmployee) {
        for (Employee employee : map.keySet()) {
            if (employee.getIdEmployee() == idEmployee) {
                int total = 0;
                for (Task task : map.get(employee)) {
                    if (task.getStatusTask().equals("Completed")) {
                        total += task.estimateDuration();
                    }
                }
                return total;
            }
        }
        return 0;
    }

    public void modifyTaskStatus(int idEmployee, int idTask) {
        for (Employee employee : map.keySet()) {
            if (employee.getIdEmployee() == idEmployee) {
                for (Task task : map.get(employee)) {
                    if (task.getIdTask() == idTask) {
                        toggleStatus(task);
                        if (task instanceof ComplexTask) {
                            for (Task subtask : ((ComplexTask) task).getSubtasks()) {
                                subtask.setStatusTask(task.getStatusTask());
                            }
                        }
                        saveData();
                        return;
                    }


                    if (task instanceof ComplexTask) {
                        for (Task subtask : ((ComplexTask) task).getSubtasks()) {
                            if (subtask.getIdTask() == idTask) {
                                toggleStatus(subtask);
                                updateComplexTaskStatus((ComplexTask) task);
                                saveData();
                                return;
                            }
                        }
                    }
                }
            }
        }
    }

    private void toggleStatus(Task task) {
        if (task.getStatusTask().equals("Completed")) {
            task.setStatusTask("Uncompleted");
        } else {
            task.setStatusTask("Completed");
        }
    }

    private void updateComplexTaskStatus(ComplexTask complexTask) {
        for (Task subtask : complexTask.getSubtasks()) {
            if (subtask.getStatusTask().equals("Uncompleted")) {
                complexTask.setStatusTask("Uncompleted");
                return;
            }
        }
        complexTask.setStatusTask("Completed");
    }

    public void saveData() {
        repository.save(map, allTasks);
    }

    public Map<Employee, List<Task>> getMap() {
        return map;
    }

    public List<Task> getAllTasks() {
        return allTasks;
    }
}