package org.tucn.pt.service;

import org.tucn.pt.model.Employee;
import org.tucn.pt.model.Task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Comparator;

public class Utility {
    private TasksManagement tasksManagement;
    public Utility(TasksManagement tasksManagement){
        this.tasksManagement=tasksManagement;
    }

    /**method that filters all employees who have a work duration greater
     * than 40 hours, sorts them in ascending order according to the work
     * duration and displays their names
     */
    public List<String> filterEmployees() {
        Map<Employee, List<Task>> map = tasksManagement.getMap();
        if (map == null || map.isEmpty()) {
            return new ArrayList<>();
        }
        List<Employee> filtered = new ArrayList<>();

        for (Employee employee : map.keySet()) {
            if (tasksManagement.calculateEmployeeWorkDuration(employee.getIdEmployee()) > 40) {
                filtered.add(employee);
            }
        }

        Collections.sort(filtered, new Comparator<Employee>() {
            public int compare(Employee a, Employee b) {
                return tasksManagement.calculateEmployeeWorkDuration(a.getIdEmployee())
                        - tasksManagement.calculateEmployeeWorkDuration(b.getIdEmployee());
            }
        });

        List<String> names = new ArrayList<>();
        for (Employee employee : filtered) {
            names.add(employee.getName());
        }
        return names;
    }

    /** method(b) that computes for each employee the number of completed
     * and uncompleted tasks, returns Map<employeeName, Map<status, count>>
     */

    public Map<String, Map<String, Integer>> computeEmployeeTasks()
    {
        Map<Employee, List<Task>> map=tasksManagement.getMap();
        if (map == null || map.isEmpty()) {
            return new HashMap<>();
        }
        Map<String, Map<String,Integer>> computedTasks=new HashMap<>();
        for(Employee employee:map.keySet())
        {
          int completed=0;
          int uncompleted=0;
          for(Task task:map.get(employee))
          {
              if(task.getStatusTask().equals("Completed"))
              {
                  completed++;
              }
              else {
                  uncompleted++;
              }
          }
            Map<String, Integer> statusCount = new HashMap<>();
            statusCount.put("Completed", completed);
            statusCount.put("Uncompleted", uncompleted);
            computedTasks.put(employee.getName(), statusCount);
        }
        return computedTasks;
    }









}