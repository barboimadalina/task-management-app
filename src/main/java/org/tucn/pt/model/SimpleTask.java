package org.tucn.pt.model;

public  class SimpleTask extends Task {
    private static final long serialVersionUID = 1L;
    private int startHour;
    private int endHour;

    public SimpleTask(int idTask, String statusTask, int startHour, int endHour) {
       super(idTask, statusTask);
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public int getStartHour() {
        return startHour;
    }
    public void setStartHour(int startHour) {
        this.startHour = startHour;
    }
    public int getEndHour() {
        return endHour;
    }
    public void setEndHour(int endHour) {
        this.endHour = endHour;
    }
    @Override
    public int estimateDuration() {
        return endHour-startHour;
    }
    @Override
    public String toString() {
        return "SimpleTask " + getIdTask() + " [" + getStatusTask() + "]"
                + " start=" + startHour + "h end=" + endHour + "h"
                + " duration=" + estimateDuration() + "h";
    }
}
