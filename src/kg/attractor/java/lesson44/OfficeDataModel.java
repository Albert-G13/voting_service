package kg.attractor.java.lesson44;

import kg.attractor.java.model.Book;
import kg.attractor.java.model.Employee;

import java.util.ArrayList;
import java.util.List;

public class OfficeDataModel {
    private List<Book> books = new ArrayList<>();
    private List<Employee> employees = new ArrayList<>();

    public OfficeDataModel(List<Book> books, List<Employee> employees) {
        this.books = books;
        this.employees = employees;
    }

    public List<Book> getBooks() {
        return books;
    }

    public List<Employee> getEmployees() {
        return employees;
    }
}
