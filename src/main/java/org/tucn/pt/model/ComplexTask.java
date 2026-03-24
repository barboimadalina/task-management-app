package org.tucn.pt.model;

import java.util.ArrayList;
import java.util.List;

public class ComplexTask extends Task {
    private static final long serialVersionUID = 1L;
    private List<Task> subtasks;
    public ComplexTask(int idTask, String statusTask) {
        super(idTask, statusTask);
        this.subtasks = new ArrayList<>();
    }
    public void addTask(Task task)
    {     if (task == this) {
        throw new IllegalArgumentException("Cannot add a task to itself");
    }
        subtasks.add(task);
    }


    public List<Task> getSubtasks()
        {
        return subtasks;
        }
        @Override
    public int estimateDuration()
        {
            int totalDuration = 0;
            for(Task task : subtasks)
                {
                totalDuration += task.estimateDuration();
                }
            return totalDuration;
        }
    @Override
    public String toString() {
        return "ComplexTask  " + getIdTask() + " [" + getStatusTask() + "]"
                + " subtasks=" + subtasks.size()
                + " duration=" + estimateDuration() + "h";
    }

}