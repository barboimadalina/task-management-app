package org.tucn.pt;
import org.tucn.pt.repository.TasksManagementRepository;
import org.tucn.pt.service.TasksManagement;
import org.tucn.pt.service.Utility;
import org.tucn.pt.ui.MainFrame;

public class Main {

    public static void main(String[] args) {
        TasksManagementRepository repository = new TasksManagementRepository("data.ser");
        TasksManagement tasksManagement = new TasksManagement(repository);
        Utility utility = new Utility(tasksManagement);
        new MainFrame(tasksManagement, utility);
    }
}