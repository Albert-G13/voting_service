package kg.attractor.java.model;

import java.util.List;

public class EmployeeModel {
    private Employee employee;
    private List<Book> currentBooks;
    private List<Book> previousBooks;

    public EmployeeModel(Employee employee, List<Book> currentBooks, List<Book> previousBooks) {
        this.employee = employee;
        this.currentBooks = currentBooks;
        this.previousBooks = previousBooks;
    }

    public Employee getEmployee() {
        return employee;
    }

    public List<Book> getCurrentBooks() {
        return currentBooks;
    }

    public List<Book> getPreviousBooks() {
        return previousBooks;
    }
}
