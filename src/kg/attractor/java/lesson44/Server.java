package kg.attractor.java.lesson44;

import com.sun.net.httpserver.HttpExchange;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import kg.attractor.java.model.Book;
import kg.attractor.java.model.Employee;
import kg.attractor.java.server.BasicServer;
import kg.attractor.java.server.ContentType;
import kg.attractor.java.server.ResponseCodes;
import util.JsonUtils;
import util.Utils;

import java.io.*;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

public class Server extends BasicServer {
    private final static Configuration freemarker = initFreeMarker();

    private static Employee currentUser = null;

    public Server(String host, int port) throws IOException {
        super(host, port);
        registerGet("/sample", this::freemarkerSampleHandler);
        registerGet("/books", this::freemarkerBooksHandler);
        registerGet("/book", this::freemarkerBookHandler);
        registerGet("/employees", this::freemarkerEmployeesHandler);
        registerGet("/login", this::loginHandler);
        registerPost("/login", this::loginPostHandler);
        registerGet("/register", this::registerHandler);
        registerPost("/register", this::registerPostHandler);
        registerGet("/profile", this::profileHandler);
    }

    private static Configuration initFreeMarker() {
        try {
            Configuration cfg = new Configuration(Configuration.VERSION_2_3_29);
            // путь к каталогу в котором у нас хранятся шаблоны
            // это может быть совершенно другой путь, чем тот, откуда сервер берёт файлы
            // которые отправляет пользователю
            cfg.setDirectoryForTemplateLoading(new File("data"));

            // прочие стандартные настройки о них читать тут
            // https://freemarker.apache.org/docs/pgui_quickstart_createconfiguration.html
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            cfg.setLogTemplateExceptions(false);
            cfg.setWrapUncheckedExceptions(true);
            cfg.setFallbackOnNullLoopVariable(false);
            return cfg;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void profileHandler(HttpExchange exchange) {
        if (currentUser == null) {
            renderTemplate(exchange, "profile.ftlh",
                    Map.of(
                            "id", 0,
                            "email", "Некий пользователь",
                            "firstName", "Неизвестно"
                    ));
        } else {
            renderTemplate(exchange, "profile.ftlh",
                    Map.of(
                            "id", currentUser.getId(),
                            "email", currentUser.getEmail(),
                            "firstName", currentUser.getFirstName()
                    ));
        }
    }

    private void loginPostHandler(HttpExchange exchange) {
        String raw = getRequestBody(exchange);

        Map<String, String> parsed = Utils.parseUrlEncoded(raw, "&");

        String email = parsed.get("email");
        String password = parsed.get("password");

        List<Employee> employees = JsonUtils.loadEmployees();

        Employee found = employees.stream()
                .filter(e -> email.equalsIgnoreCase(e.getEmail()))
                .findFirst()
                .orElse(null);

        if (found == null || !Objects.equals(found.getPassword(), password)) {

            renderTemplate(exchange, "login.ftlh", Map.of("error", "Неверный email или пароль"));

            return;

        }

        currentUser = found;

        renderTemplate(exchange, "profile.ftlh", Map.of("id", found.getId(),
                "email", found.getEmail(),
                "firstName", found.getFirstName()));

    }

    private void registerPostHandler(HttpExchange exchange){
        String raw = getRequestBody(exchange);

        Map<String, String> parsed = Utils.parseUrlEncoded(raw, "&");

        String email = parsed.get("email");
        String firstName = parsed.get("firstName");
        String password = parsed.get("password");

        List<Employee> employees = JsonUtils.loadEmployees();

        boolean exists = employees.stream()
                .anyMatch(e -> email.equalsIgnoreCase(e.getEmail()));

        String message;

        if (exists){
            message = "Регистрация не удалась: пользователь уже существует";
        } else {
            Employee newEmp = new Employee(
                    employees.size() + 1,
                    firstName, "", "",
                    List.of(),
                    email,
                    password
            );

            employees.add(newEmp);
            JsonUtils.writeEmployee(employees);

            message = "Регистрация прошла успешно!";
        }

        renderTemplate(exchange, "register_result.ftlh", Map.of("message", message));
    }

    private void registerHandler(HttpExchange exchange){
        renderTemplate(exchange, "register.ftlh", Map.of());
    }

    private void loginHandler(HttpExchange exchange) {
        renderTemplate(exchange, "login.ftlh", Map.of());
    }

    private void freemarkerEmployeesHandler(HttpExchange exchange){
        List<EmployeeModel> employeesWithBooks = getEmployeesBooks();
        renderTemplate(exchange, "employees.ftlh",
                java.util.Map.of("employees", employeesWithBooks));
    }

    private void freemarkerBookHandler(HttpExchange exchange){
        renderTemplate(exchange, "book.ftlh", getOfficeDataModel());
    }

    private void freemarkerBooksHandler(HttpExchange exchange){
        renderTemplate(exchange, "books.ftlh", getOfficeDataModel());
    }

    private void freemarkerSampleHandler(HttpExchange exchange) {
        renderTemplate(exchange, "sample.html", getSampleDataModel());
    }

    protected void renderTemplate(HttpExchange exchange, String templateFile, Object dataModel) {
        try {
            // Загружаем шаблон из файла по имени.
            // Шаблон должен находится по пути, указанном в конфигурации
            Template temp = freemarker.getTemplate(templateFile);

            // freemarker записывает преобразованный шаблон в объект класса writer
            // а наш сервер отправляет клиенту массивы байт
            // по этому нам надо сделать "мост" между этими двумя системами

            // создаём поток, который сохраняет всё, что в него будет записано в байтовый массив
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            // создаём объект, который умеет писать в поток и который подходит для freemarker
            try (OutputStreamWriter writer = new OutputStreamWriter(stream)) {

                // обрабатываем шаблон заполняя его данными из модели
                // и записываем результат в объект "записи"
                temp.process(dataModel, writer);
                writer.flush();

                // получаем байтовый поток
                var data = stream.toByteArray();

                // отправляем результат клиенту
                sendByteData(exchange, ResponseCodes.OK, ContentType.TEXT_HTML, data);
            }
        } catch (IOException | TemplateException e) {
            e.printStackTrace();
        }
    }

    private List<EmployeeModel> getEmployeesBooks() {
        List<Employee> employees = JsonUtils.loadEmployees();
        List<Book> books = JsonUtils.loadBooks();

        Map<Integer, Book> bookById = books.stream()
                .collect(Collectors.toMap(Book::getId, b -> b));

        return employees.stream()
                .map(e -> new EmployeeModel(e,books.stream()
                                .filter(b -> b.isIssued() && b.getIssuedToEmployeeId() == e.getId())
                                .toList(),
                        e.getPrevBooks().stream()
                                .map((bookById::get))
                                .filter(Objects::nonNull)
                                .toList()
                ))
                .toList();
    }

    private OfficeDataModel getOfficeDataModel(){

        List<Book> books = JsonUtils.loadBooks();
        List<Employee> employees = JsonUtils.loadEmployees();

        return new OfficeDataModel(books, employees);
    }

    private SampleDataModel getSampleDataModel() {
        // возвращаем экземпляр тестовой модели-данных
        // которую freemarker будет использовать для наполнения шаблона
        return new SampleDataModel();
    }
}
