package kg.attractor.java.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateException;
import freemarker.template.TemplateExceptionHandler;
import kg.attractor.java.model.*;
import util.JsonUtils;
import util.Utils;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class Server {
    private final HttpServer server;
    private final String dataDir = "data";
    private Map<String, RouteHandler> routes = new HashMap<>();
    private final static Configuration freemarker = initFreeMarker();

    public Server(String host, int port) throws IOException {
        this.server = createServer(host, port);
        registerCommonHandlers();

        registerGet("/sample", this::freemarkerSampleHandler);
        registerGet("/books", this::freemarkerBooksHandler);
        registerGet("/book", this::freemarkerBookHandler);
        registerGet("/employees", this::freemarkerEmployeesHandler);
        registerGet("/login", this::loginHandler);
        registerPost("/login", this::loginPostHandler);
        registerGet("/register", this::registerHandler);
        registerPost("/register", this::registerPostHandler);
        registerGet("/profile", this::profileHandler);
        registerGet("/logout", this::logoutHandler);
        registerGet("/givebook", this::giveBookGetHandler);
        registerPost("/givebook", this::giveBookPostHandler);
        registerGet("/returnbook", this::returnBookGetHandler);
        registerPost("/returnbook", this::returnBookPostHandler);
    }

    private void returnBookPostHandler(HttpExchange exchange) {
        String raw = getRequestBody(exchange);
        Map<String, String> parsed = Utils.parseUrlEncoded(raw, "&");

        int employeeId = Integer.parseInt(parsed.get("employeeId"));
        int bookId = Integer.parseInt(parsed.get("bookId"));

        List<Employee> employees = JsonUtils.loadEmployees();
        List<Book> books = JsonUtils.loadBooks();

        Employee employee = employees.stream()
                .filter( e -> e.getId() == employeeId)
                .findFirst()
                .orElse(null);

        Book book = books.stream()
                .filter(b -> b.getId() == bookId)
                .findFirst()
                .orElse(null);

        if (employee == null || book == null){
            renderTemplate(exchange, "returnbook.ftlh",
                    Map.of( "message", "Сотрудник или книга не найдены"));
            return;
        }

        if (!book.isIssued() || book.getIssuedToEmployeeId() != employeeId){
            renderTemplate(exchange, "returnbook.ftlh",
                    Map.of("message", "Книга не находится у сотрудника"));

            return;
        }

        book.setIssued(false);
        book.setIssuedToEmployeeId(0);

        employee.getPrevBooks().add(bookId);

        JsonUtils.writeBooks(books);
        JsonUtils.writeEmployee(employees);

        renderTemplate(exchange, "returnbook.ftlh",
                Map.of("message", "Книга возвращена"));


    }

    private void returnBookGetHandler(HttpExchange exchange) {
        List<Employee> employees = JsonUtils.loadEmployees();
        List<Book> books = JsonUtils.loadBooks();

        renderTemplate(exchange, "returnbook.ftlh",
                Map.of(
                        "employees", employees,
                        "books", books
                ));
    }

    private void giveBookPostHandler(HttpExchange exchange){
        String raw = getRequestBody(exchange);
        Map<String, String> parsed = Utils.parseUrlEncoded(raw, "&");

        int employeeId = Integer.parseInt((parsed.get("employeeId")));
        int bookId = Integer.parseInt(parsed.get("bookId"));

        List<Employee> employees = JsonUtils.loadEmployees();
        List<Book> books = JsonUtils.loadBooks();

        Employee employee = employees.stream()
                .filter(e -> e.getId() == employeeId)
                .findFirst()
                .orElse(null);

        Book book = books.stream()
                .filter(b -> b.getId() == bookId)
                .findFirst()
                .orElse(null);

        if (employee == null || book == null){
            renderTemplate(exchange, "givebook.ftlh",
                    Map.of( "message", "Сотрудник или книга не найдены"));
            return;
        }

        long booksIssued = books.stream()
                .filter(b -> b.isIssued() && b.getIssuedToEmployeeId() == employeeId)
                .count();

        if (booksIssued >= 2){
            renderTemplate(exchange, "givebook.ftlh",
                    Map.of("message", "Нельзя выдать сотруднику больше 2 книг"));
            return;
        }

        if (book.isIssued()){
            renderTemplate(exchange, "givebook.ftlh",
                    Map.of("message", "Книга занята"));
            return;
        }

        book.setIssued(true);
        book.setIssuedToEmployeeId(employeeId);

        JsonUtils.writeBooks(books);

        renderTemplate(exchange, "givebook.ftlh",
                Map.of("message", "Книга выдана"));
    }

    private void giveBookGetHandler(HttpExchange exchange) {
        List<Employee> employees = JsonUtils.loadEmployees();
        List<Book> books = JsonUtils.loadBooks();

        renderTemplate(exchange, "givebook.ftlh",
                Map.of(
                        "employees", employees,
                        "books", books
                ));
    }

    private void logoutHandler(HttpExchange exchange) {
        Cookie logoutCookie = Cookie.make("sessionId", "");
        logoutCookie.setMaxAge(0);
        logoutCookie.setHttpOnly(true);

        setCookie(exchange, logoutCookie);

        renderTemplate(exchange, "login.ftlh",
                Map.of("info", "Вы вышли из аккаунта"));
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
        String cookieHeader = getCookie(exchange);
        Map<String, String> cookies = Cookie.parse(cookieHeader);

        String sessionId = cookies.get("sessionId");
        Employee user = SessionStorage.get(sessionId);

        if (user == null) {
            renderTemplate(exchange, "profile.ftlh",
                    Map.of(
                            "id", 0,
                            "email", "Некий пользователь",
                            "firstName", "Неизвестно"
                    ));
        } else {
            List<Book> books = JsonUtils.loadBooks();

            List<Book> currentBooks = books.stream()
                    .filter(b -> b.isIssued() && b.getIssuedToEmployeeId() == user.getId())
                    .toList();

            List<Book> prevBooks = books.stream()
                    .filter(b -> user.getPrevBooks().contains(b.getId()))
                    .toList();
            renderTemplate(exchange, "profile.ftlh",
                    Map.of(
                            "id", user.getId(),
                            "email", user.getEmail(),
                            "firstName", user.getFirstName(),
                            "showLogout", true,
                            "currentBooks", currentBooks,
                            "prevBooks", prevBooks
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

        String sessionId = UUID.randomUUID().toString();
        SessionStorage.save(sessionId, found);

        Cookie<String> sessionCookie = Cookie.make("sessionId", sessionId);
        sessionCookie.setMaxAge(600);
        sessionCookie.setHttpOnly(true);
        setCookie(exchange, sessionCookie);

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
                Map.of("employees", employeesWithBooks));
    }

    private void freemarkerBookHandler(HttpExchange exchange){
        String query = getQueryParams(exchange);
        Map<String, String> params = Utils.parseUrlEncoded(query, "&");

        int id = Integer.parseInt(params.get("id"));
        List<Book> books = JsonUtils.loadBooks();

        Book book = books.stream()
                .filter(b -> b.getId() == id)
                .findFirst()
                .orElse(null);

        if (book == null) {
            renderTemplate(exchange, "book.ftlh",
                    Map.of("message", "Книга не найдена"));
            return;
        }

        renderTemplate(exchange, "book.ftlh", Map.of("book", book));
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
                                .toList()))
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

    private static HttpServer createServer(String host, int port) throws IOException {
        var msg = "Starting server on http://%s:%s/%n";
        System.out.printf(msg, host, port);
        var address = new InetSocketAddress(host, port);
        return HttpServer.create(address, 50);
    }

    private void registerCommonHandlers() {
        // самый основной обработчик, который будет определять
        // какие обработчики вызывать в дальнейшем
        server.createContext("/", this::handleIncomingServerRequests);

        // специфичные обработчики, которые выполняют свои действия
        // в зависимости от типа запроса

        // обработчик для корневого запроса
        // именно этот обработчик отвечает что отображать,
        // когда пользователь запрашивает localhost:9889
        registerGet("/", exchange -> sendFile(exchange, makeFilePath("index.html"), ContentType.TEXT_HTML));

        // эти обрабатывают запросы с указанными расширениями
        registerFileHandler(".css", ContentType.TEXT_CSS);
        registerFileHandler(".html", ContentType.TEXT_HTML);
        registerFileHandler(".jpg", ContentType.IMAGE_JPEG);
        registerFileHandler(".png", ContentType.IMAGE_PNG);

    }

    private static String makeKey(String method, String route) {
        route = ensureStartsWithSlash(route);
        return String.format("%s %s", method.toUpperCase(), route);
    }

    private static String makeKey(HttpExchange exchange) {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        if (path.endsWith("/") && path.length() > 1){
            path = path.substring(0, path.length() - 1);
        }

        int index = path.lastIndexOf(".");
        String extOrPath = index != -1 ? path.substring(index).toLowerCase() : path;

        return makeKey(method, extOrPath);
    }

    private static String ensureStartsWithSlash(String route){
        if (route.startsWith(".")) return route;
        return route.startsWith("/") ? route : "/" + route;
    }

    private static void setContentType(HttpExchange exchange, ContentType type) {
        exchange.getResponseHeaders().set("Content-Type", String.valueOf(type));
    }

    protected final void registerPost(String route, RouteHandler handler) {
        registerGenericHandler("POST", route, handler);
    }

    protected final void registerGet(String route, RouteHandler handler) {
        registerGenericHandler("GET", route, handler);
    }

    private void registerGenericHandler(String method, String route, RouteHandler handler){
        getRoutes().put(makeKey(method, route), handler);
    }

    protected final void registerFileHandler(String fileExt, ContentType type) {
        registerGet(fileExt, exchange -> sendFile(exchange, makeFilePath(exchange), type));
    }

    protected final Map<String, RouteHandler> getRoutes() {
        return routes;
    }

    protected final void sendFile(HttpExchange exchange, Path pathToFile, ContentType contentType) {
        try {
            if (Files.notExists(pathToFile)) {
                respond404(exchange);
                return;
            }
            var data = Files.readAllBytes(pathToFile);
            sendByteData(exchange, ResponseCodes.OK, contentType, data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Path makeFilePath(HttpExchange exchange) {
        return makeFilePath(exchange.getRequestURI().getPath());
    }

    protected Path makeFilePath(String... s) {
        return Path.of(dataDir, s);
    }

    protected final void sendByteData(HttpExchange exchange, ResponseCodes responseCode,
                                      ContentType contentType, byte[] data) throws IOException {
        try (var output = exchange.getResponseBody()) {
            setContentType(exchange, contentType);
            exchange.sendResponseHeaders(responseCode.getCode(), 0);
            output.write(data);
            output.flush();
        }
    }

    private void respond404(HttpExchange exchange) {
        try {
            var data = "404 Not found".getBytes();
            sendByteData(exchange, ResponseCodes.NOT_FOUND, ContentType.TEXT_PLAIN, data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleIncomingServerRequests(HttpExchange exchange) {
        var route = getRoutes().getOrDefault(makeKey(exchange), this::respond404);
        route.handle(exchange);
    }

    protected static String getContentType(HttpExchange exchange){
        return exchange.getRequestHeaders()
                .getOrDefault("Content-Type", List.of(""))
                .getFirst();
    }

    protected static String getRequestBody(HttpExchange exchange){
        InputStream is = exchange.getRequestBody();
        Charset charset = StandardCharsets.UTF_8;
        InputStreamReader isr = new InputStreamReader(is, charset);


        try(BufferedReader br = new BufferedReader(isr)){
            return br.lines().collect(Collectors.joining(""));
        }catch (IOException e){
            e.printStackTrace();
        }

        return "";
    }

    protected static void setCookie(HttpExchange exchange, Cookie cookie){
        exchange.getResponseHeaders().add("Set-Cookie", cookie.toString());
    }

    protected static String getCookie(HttpExchange exchange){
        return exchange.getRequestHeaders()
                .getOrDefault("Cookie", List.of(""))
                .getFirst();
    }

    protected String getQueryParams(HttpExchange exchange){
        String query = exchange.getRequestURI().getQuery();
        return Objects.nonNull(query) ? query : "";
    }

    public final void start() {
        server.start();
    }
}
