package org.tucn.pt.model;
import java.io.Serializable;

public class Employee implements Serializable {
    private static final long serialVersionUID = 1L;
    private int idEmployee;
    private String name;

    public Employee(int idEmployee, String name) {
        this.idEmployee = idEmployee;
        this.name = name;
    }
    public int getIdEmployee() {
        return idEmployee;
    }
    public void setIdEmployee(int idEmployee) {
        this.idEmployee = idEmployee;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
   @Override
    public String toString(){
        return String.format("Employee [idEmployee=%d, name=%s]", idEmployee, name);
    }
    @Override
    public boolean equals(Object o)
    {
        if (this==o) return true;
        if(!(o instanceof Employee other)) return false;
        return idEmployee==other.idEmployee;
    }
    @Override
    public int hashCode()
    {
        return Integer.hashCode(idEmployee);
    }

}