package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import kg.attractor.java.model.Book;
import kg.attractor.java.model.Employee;

import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonUtils {

    private static final Gson gson = new Gson();
    private static final String pathOfBooks = "src/data/books.json";
    private static final String pathOfEmployee = "src/data/employee.json";

    public static void writeEmployee(List<Employee> employees){
        jsonWriter(pathOfEmployee, employees);
    }

    public static void writeBooks(List<Book> books){
        jsonWriter(pathOfBooks, books);
    }

    public static List<Employee> loadEmployees(){
        return jsonReader(pathOfEmployee, Employee.class);
    }

    public static List<Book> loadBooks(){
        return jsonReader(pathOfBooks, Book.class);
    }

    public static <T> void jsonWriter(String filePath, List<T> list) {

        try {
            Gson gsonPretty = new GsonBuilder().setPrettyPrinting().create();

            String json = gsonPretty.toJson(list);

            Files.writeString(Path.of(filePath), json, StandardCharsets.UTF_8);

        } catch (IOException e) {
            throw new RuntimeException("Ошибка записи файла: " + filePath, e);
        }
    }

    public static <T> List<T> jsonReader(String filePath, Class<T> tClass){
        try (FileReader reader = new FileReader(filePath)) {

            Type listType = TypeToken.getParameterized(List.class, tClass).getType();

            return gson.fromJson(reader, listType);

        }catch (IOException e){
            throw new RuntimeException("Ошибка чтения файла: " + filePath, e);
        }
    }
}
